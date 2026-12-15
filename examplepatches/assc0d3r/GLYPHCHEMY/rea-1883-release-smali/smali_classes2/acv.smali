.class public final Lacv;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lyw;


# static fields
.field public static final a:J

.field private static final m:J


# instance fields
.field private final A:Laee;

.field private final B:Lahy;

.field private final C:Lagq;

.field private final D:Lzpm;

.field private E:Lagq;

.field private final F:Lmbk;

.field private final G:Ljz;

.field public final b:Ladci;

.field public final c:Ljava/lang/Object;

.field public d:Z

.field public e:Lza;

.field public f:Laff;

.field public final g:Ladb;

.field public final h:Laii;

.field public final i:Ladby;

.field public j:Laga;

.field public final k:Laalt;

.field public l:Ljz;

.field private final n:Lzf;

.field private final o:Lzb;

.field private final p:Laef;

.field private final q:Laeh;

.field private final r:Laih;

.field private final s:Lzw;

.field private final t:Laez;

.field private u:Lagx;

.field private v:Ladds;

.field private w:Ljava/util/Map;

.field private x:Ladds;

.field private y:Ladds;

.field private z:Ladds;


# direct methods
.method static constructor <clinit>()V
    .locals 2

    .line 1
    sget v0, Ladba;->b:I

    .line 2
    .line 3
    const/16 v0, 0x2bc

    .line 4
    .line 5
    sget-object v1, Ladbc;->c:Ladbc;

    .line 6
    .line 7
    invoke-static {v0, v1}, Lacyo;->M(ILadbc;)J

    .line 8
    .line 9
    .line 10
    move-result-wide v0

    .line 11
    sput-wide v0, Lacv;->m:J

    .line 12
    .line 13
    const/16 v0, 0xc8

    .line 14
    .line 15
    sget-object v1, Ladbc;->c:Ladbc;

    .line 16
    .line 17
    invoke-static {v0, v1}, Lacyo;->M(ILadbc;)J

    .line 18
    .line 19
    .line 20
    move-result-wide v0

    .line 21
    sput-wide v0, Lacv;->a:J

    .line 22
    .line 23
    return-void
.end method

.method public constructor <init>(Lzf;Lzb;Ladci;Lzpm;Ljz;Lagq;Laef;Laee;Laeh;Ladb;Lagq;Laih;Lzw;Laii;Laez;Lmbk;Lahy;Laalt;)V
    .locals 11

    move-object/from16 v1, p5

    move-object/from16 v2, p6

    move-object/from16 v3, p7

    move-object/from16 v4, p8

    move-object/from16 v5, p9

    move-object/from16 v6, p10

    move-object/from16 v7, p13

    move-object/from16 v8, p15

    const-string v9, "scope"

    invoke-static {p3, v9}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    const-string v9, "threads"

    invoke-static {p4, v9}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    const-string v9, "strictMode"

    invoke-static {v1, v9}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    const-string v9, "timeSource"

    invoke-static {v2, v9}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    const-string v9, "camera2Quirks"

    invoke-static {v3, v9}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    const-string v9, "camera2DeviceManager"

    invoke-static {v4, v9}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    const-string v9, "camera2SystemState"

    invoke-static {v5, v9}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    const-string v9, "cameraStatusMonitor"

    invoke-static {v6, v9}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    const-string v9, "concurrentSessionSequencers"

    move-object/from16 v10, p11

    invoke-static {v10, v9}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    const-string v9, "cameraSurfaceManager"

    invoke-static {v7, v9}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    const-string v9, "captureSessionFactory"

    invoke-static {v8, v9}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iput-object p1, p0, Lacv;->n:Lzf;

    iput-object p2, p0, Lacv;->o:Lzb;

    iput-object p3, p0, Lacv;->b:Ladci;

    iput-object p4, p0, Lacv;->D:Lzpm;

    iput-object v1, p0, Lacv;->G:Ljz;

    iput-object v2, p0, Lacv;->C:Lagq;

    iput-object v3, p0, Lacv;->p:Laef;

    iput-object v4, p0, Lacv;->A:Laee;

    iput-object v5, p0, Lacv;->q:Laeh;

    iput-object v6, p0, Lacv;->g:Ladb;

    move-object/from16 p1, p12

    iput-object p1, p0, Lacv;->r:Laih;

    iput-object v7, p0, Lacv;->s:Lzw;

    move-object/from16 p1, p14

    iput-object p1, p0, Lacv;->h:Laii;

    iput-object v8, p0, Lacv;->t:Laez;

    move-object/from16 p1, p16

    iput-object p1, p0, Lacv;->F:Lmbk;

    move-object/from16 p1, p17

    iput-object p1, p0, Lacv;->B:Lahy;

    move-object/from16 p1, p18

    iput-object p1, p0, Lacv;->k:Laalt;

    new-instance p1, Ljava/lang/Object;

    invoke-direct {p1}, Ljava/lang/Object;-><init>()V

    iput-object p1, p0, Lacv;->c:Ljava/lang/Object;

    const/4 p1, 0x1

    iput-boolean p1, p0, Lacv;->d:Z

    sget-object p1, Lyu;->a:Lyu;

    iput-object p1, p0, Lacv;->l:Ljz;

    new-instance p1, Laio;

    invoke-virtual {p0}, Lacv;->f()Ljava/lang/String;

    move-result-object p2

    invoke-direct {p1, p2}, Laio;-><init>(Ljava/lang/String;)V

    iput-object p1, p0, Lacv;->E:Lagq;

    new-instance p1, Ladby;

    .line 2
    invoke-direct {p1}, Ladby;-><init>()V

    iput-object p1, p0, Lacv;->i:Ladby;

    new-instance p1, Lpi;

    const/16 p2, 0xa

    const/4 v0, 0x0

    .line 3
    invoke-direct {p1, p0, v0, p2}, Lpi;-><init>(Lacv;Lacvx;I)V

    const/4 p2, 0x0

    const/4 v1, 0x3

    .line 4
    invoke-static {p3, v0, p2, p1, v1}, Lacyz;->n(Ladci;Lacwc;ILacxw;I)Ladds;

    move-result-object p1

    iput-object p1, p0, Lacv;->y:Ladds;

    new-instance p1, Lpi;

    const/16 v2, 0xb

    .line 5
    invoke-direct {p1, p0, v0, v2, v0}, Lpi;-><init>(Lacv;Lacvx;I[B)V

    .line 6
    invoke-static {p3, v0, p2, p1, v1}, Lacyz;->n(Ladci;Lacwc;ILacxw;I)Ladds;

    move-result-object p1

    iput-object p1, p0, Lacv;->z:Ladds;

    return-void
.end method


# virtual methods
.method public final a(Lacvx;)Ljava/lang/Object;
    .locals 5

    .line 1
    instance-of v0, p1, Lact;

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    move-object v0, p1

    .line 6
    check-cast v0, Lact;

    .line 7
    .line 8
    iget v1, v0, Lact;->c:I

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
    iput v1, v0, Lact;->c:I

    .line 18
    .line 19
    goto :goto_0

    .line 20
    :cond_0
    new-instance v0, Lact;

    .line 21
    .line 22
    invoke-direct {v0, p0, p1}, Lact;-><init>(Lacv;Lacvx;)V

    .line 23
    .line 24
    .line 25
    :goto_0
    iget-object p1, v0, Lact;->a:Ljava/lang/Object;

    .line 26
    .line 27
    sget-object v1, Lacwf;->a:Lacwf;

    .line 28
    .line 29
    iget v2, v0, Lact;->c:I

    .line 30
    .line 31
    const/4 v3, 0x1

    .line 32
    if-eqz v2, :cond_2

    .line 33
    .line 34
    if-ne v2, v3, :cond_1

    .line 35
    .line 36
    invoke-static {p1}, Lacsp;->P(Ljava/lang/Object;)V

    .line 37
    .line 38
    .line 39
    goto :goto_2

    .line 40
    :cond_1
    new-instance p0, Ljava/lang/IllegalStateException;

    .line 41
    .line 42
    const-string p1, "call to \'resume\' before \'invoke\' with coroutine"

    .line 43
    .line 44
    invoke-direct {p0, p1}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 45
    .line 46
    .line 47
    throw p0

    .line 48
    :cond_2
    invoke-static {p1}, Lacsp;->P(Ljava/lang/Object;)V

    .line 49
    .line 50
    .line 51
    invoke-virtual {p0}, Ljava/lang/Object;->toString()Ljava/lang/String;

    .line 52
    .line 53
    .line 54
    iget-object p1, p0, Lacv;->c:Ljava/lang/Object;

    .line 55
    .line 56
    monitor-enter p1

    .line 57
    :try_start_0
    iget-object v2, p0, Lacv;->l:Ljz;

    .line 58
    .line 59
    sget-object v4, Lyp;->a:Lyp;

    .line 60
    .line 61
    invoke-static {v2, v4}, Lacyo;->k(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 62
    .line 63
    .line 64
    move-result v2

    .line 65
    if-eqz v2, :cond_3

    .line 66
    .line 67
    invoke-virtual {p0}, Ljava/lang/Object;->toString()Ljava/lang/String;

    .line 68
    .line 69
    .line 70
    sget-object v1, Ljava/lang/Boolean;->TRUE:Ljava/lang/Boolean;

    .line 71
    .line 72
    goto :goto_1

    .line 73
    :cond_3
    iget-object v2, p0, Lacv;->l:Ljz;

    .line 74
    .line 75
    sget-object v4, Lyq;->a:Lyq;

    .line 76
    .line 77
    invoke-static {v2, v4}, Lacyo;->k(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 78
    .line 79
    .line 80
    move-result v2

    .line 81
    if-nez v2, :cond_4

    .line 82
    .line 83
    const-string v0, "CXCP"

    .line 84
    .line 85
    new-instance v1, Ljava/lang/StringBuilder;

    .line 86
    .line 87
    invoke-direct {v1}, Ljava/lang/StringBuilder;-><init>()V

    .line 88
    .line 89
    .line 90
    invoke-virtual {v1, p0}, Ljava/lang/StringBuilder;->append(Ljava/lang/Object;)Ljava/lang/StringBuilder;

    .line 91
    .line 92
    .line 93
    const-string p0, "#awaitClosed: Controller isn\'t closing!"

    .line 94
    .line 95
    invoke-virtual {v1, p0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 96
    .line 97
    .line 98
    invoke-virtual {v1}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 99
    .line 100
    .line 101
    move-result-object p0

    .line 102
    invoke-static {v0, p0}, Landroid/util/Log;->w(Ljava/lang/String;Ljava/lang/String;)I

    .line 103
    .line 104
    .line 105
    sget-object v1, Ljava/lang/Boolean;->FALSE:Ljava/lang/Boolean;
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 106
    .line 107
    :goto_1
    monitor-exit p1

    .line 108
    goto :goto_3

    .line 109
    :cond_4
    monitor-exit p1

    .line 110
    iget-object p0, p0, Lacv;->i:Ladby;

    .line 111
    .line 112
    iput v3, v0, Lact;->c:I

    .line 113
    .line 114
    invoke-virtual {p0, v0}, Ladef;->C(Lacvx;)Ljava/lang/Object;

    .line 115
    .line 116
    .line 117
    move-result-object p0

    .line 118
    if-eq p0, v1, :cond_5

    .line 119
    .line 120
    :goto_2
    sget-object v1, Ljava/lang/Boolean;->TRUE:Ljava/lang/Boolean;

    .line 121
    .line 122
    :cond_5
    :goto_3
    return-object v1

    .line 123
    :catchall_0
    move-exception p0

    .line 124
    monitor-exit p1

    .line 125
    throw p0
.end method

.method public final b()V
    .locals 6

    .line 1
    const-string v0, "Camera close by ID request failed for "

    .line 2
    .line 3
    iget-object v1, p0, Lacv;->c:Ljava/lang/Object;

    .line 4
    .line 5
    monitor-enter v1

    .line 6
    :try_start_0
    invoke-virtual {p0}, Lacv;->i()Z

    .line 7
    .line 8
    .line 9
    move-result v2

    .line 10
    if-nez v2, :cond_5

    .line 11
    .line 12
    sget-object v2, Lyq;->a:Lyq;

    .line 13
    .line 14
    iput-object v2, p0, Lacv;->l:Ljz;

    .line 15
    .line 16
    invoke-virtual {p0}, Ljava/lang/Object;->toString()Ljava/lang/String;

    .line 17
    .line 18
    .line 19
    iget-object v2, p0, Lacv;->j:Laga;

    .line 20
    .line 21
    iget-object v3, p0, Lacv;->f:Laff;

    .line 22
    .line 23
    const/4 v4, 0x0

    .line 24
    iput-object v4, p0, Lacv;->j:Laga;

    .line 25
    .line 26
    iput-object v4, p0, Lacv;->f:Laff;

    .line 27
    .line 28
    iget-object v5, p0, Lacv;->v:Ladds;

    .line 29
    .line 30
    if-eqz v5, :cond_0

    .line 31
    .line 32
    invoke-interface {v5, v4}, Ladds;->t(Ljava/util/concurrent/CancellationException;)V

    .line 33
    .line 34
    .line 35
    :cond_0
    iget-object v5, p0, Lacv;->x:Ladds;

    .line 36
    .line 37
    if-eqz v5, :cond_1

    .line 38
    .line 39
    invoke-interface {v5, v4}, Ladds;->t(Ljava/util/concurrent/CancellationException;)V

    .line 40
    .line 41
    .line 42
    :cond_1
    iput-object v4, p0, Lacv;->x:Ladds;

    .line 43
    .line 44
    iget-object v5, p0, Lacv;->y:Ladds;

    .line 45
    .line 46
    if-eqz v5, :cond_2

    .line 47
    .line 48
    invoke-interface {v5, v4}, Ladds;->t(Ljava/util/concurrent/CancellationException;)V

    .line 49
    .line 50
    .line 51
    :cond_2
    iput-object v4, p0, Lacv;->y:Ladds;

    .line 52
    .line 53
    iget-object v5, p0, Lacv;->z:Ladds;

    .line 54
    .line 55
    if-eqz v5, :cond_3

    .line 56
    .line 57
    invoke-interface {v5, v4}, Ladds;->t(Ljava/util/concurrent/CancellationException;)V

    .line 58
    .line 59
    .line 60
    :cond_3
    iput-object v4, p0, Lacv;->z:Ladds;

    .line 61
    .line 62
    iget-object v4, p0, Lacv;->g:Ladb;

    .line 63
    .line 64
    instance-of v5, v4, Ljava/lang/AutoCloseable;

    .line 65
    .line 66
    if-eqz v5, :cond_6

    .line 67
    .line 68
    invoke-interface {v4}, Ljava/lang/AutoCloseable;->close()V

    .line 69
    .line 70
    .line 71
    invoke-virtual {p0, v3, v2}, Lacv;->j(Laff;Laga;)V

    .line 72
    .line 73
    .line 74
    iget-object v2, p0, Lacv;->o:Lzb;

    .line 75
    .line 76
    iget-object v2, v2, Lzb;->n:Lzd;

    .line 77
    .line 78
    iget-boolean v2, v2, Lzd;->d:Z

    .line 79
    .line 80
    if-nez v2, :cond_4

    .line 81
    .line 82
    iget-object v2, p0, Lacv;->p:Laef;

    .line 83
    .line 84
    invoke-virtual {p0}, Lacv;->f()Ljava/lang/String;

    .line 85
    .line 86
    .line 87
    move-result-object v3

    .line 88
    invoke-virtual {v2, v3}, Laef;->a(Ljava/lang/String;)Z

    .line 89
    .line 90
    .line 91
    move-result v2

    .line 92
    if-eqz v2, :cond_5

    .line 93
    .line 94
    :cond_4
    invoke-virtual {p0}, Lacv;->f()Ljava/lang/String;

    .line 95
    .line 96
    .line 97
    move-result-object v2

    .line 98
    invoke-static {v2}, Laju;->a(Ljava/lang/String;)Ljava/lang/String;

    .line 99
    .line 100
    .line 101
    invoke-virtual {p0}, Ljava/lang/Object;->toString()Ljava/lang/String;

    .line 102
    .line 103
    .line 104
    iget-object v2, p0, Lacv;->A:Laee;

    .line 105
    .line 106
    invoke-virtual {p0}, Lacv;->f()Ljava/lang/String;

    .line 107
    .line 108
    .line 109
    move-result-object p0

    .line 110
    const-string v3, "cameraId"

    .line 111
    .line 112
    invoke-static {p0, v3}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 113
    .line 114
    .line 115
    new-instance v3, Lafq;

    .line 116
    .line 117
    invoke-direct {v3, p0}, Lafq;-><init>(Ljava/lang/String;)V

    .line 118
    .line 119
    .line 120
    iget-object v2, v2, Laee;->c:Lagb;

    .line 121
    .line 122
    invoke-virtual {v2, v3}, Lagb;->h(Ljava/lang/Object;)Z

    .line 123
    .line 124
    .line 125
    move-result v2

    .line 126
    if-nez v2, :cond_5

    .line 127
    .line 128
    invoke-static {p0}, Laju;->a(Ljava/lang/String;)Ljava/lang/String;

    .line 129
    .line 130
    .line 131
    move-result-object p0

    .line 132
    new-instance v2, Ljava/lang/StringBuilder;

    .line 133
    .line 134
    invoke-direct {v2, v0}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    .line 135
    .line 136
    .line 137
    invoke-virtual {v2, p0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 138
    .line 139
    .line 140
    const/16 p0, 0x21

    .line 141
    .line 142
    invoke-virtual {v2, p0}, Ljava/lang/StringBuilder;->append(C)Ljava/lang/StringBuilder;

    .line 143
    .line 144
    .line 145
    invoke-virtual {v2}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 146
    .line 147
    .line 148
    move-result-object p0

    .line 149
    const-string v0, "CXCP"

    .line 150
    .line 151
    invoke-static {v0, p0}, Landroid/util/Log;->e(Ljava/lang/String;Ljava/lang/String;)I

    .line 152
    .line 153
    .line 154
    iget-object p0, v3, Lafq;->b:Ladby;

    .line 155
    .line 156
    sget-object v0, Lactx;->a:Lactx;

    .line 157
    .line 158
    invoke-virtual {p0, v0}, Ladef;->S(Ljava/lang/Object;)Z
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 159
    .line 160
    .line 161
    :cond_5
    monitor-exit v1

    .line 162
    return-void

    .line 163
    :cond_6
    :try_start_1
    new-instance p0, Ljava/lang/IllegalArgumentException;

    .line 164
    .line 165
    invoke-direct {p0}, Ljava/lang/IllegalArgumentException;-><init>()V

    .line 166
    .line 167
    .line 168
    throw p0
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 169
    :catchall_0
    move-exception p0

    .line 170
    monitor-exit v1

    .line 171
    throw p0
.end method

.method public final c(Z)V
    .locals 1

    .line 1
    iget-object v0, p0, Lacv;->c:Ljava/lang/Object;

    .line 2
    .line 3
    monitor-enter v0

    .line 4
    :try_start_0
    iput-boolean p1, p0, Lacv;->d:Z
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 5
    .line 6
    monitor-exit v0

    .line 7
    return-void

    .line 8
    :catchall_0
    move-exception p0

    .line 9
    monitor-exit v0

    .line 10
    throw p0
.end method

.method public final d()V
    .locals 1

    .line 1
    iget-object v0, p0, Lacv;->c:Ljava/lang/Object;

    .line 2
    .line 3
    monitor-enter v0

    .line 4
    :try_start_0
    invoke-virtual {p0}, Lacv;->g()V
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 5
    .line 6
    .line 7
    monitor-exit v0

    .line 8
    return-void

    .line 9
    :catchall_0
    move-exception p0

    .line 10
    monitor-exit v0

    .line 11
    throw p0
.end method

.method public final e(Ljava/util/Map;)V
    .locals 2

    .line 1
    iget-object v0, p0, Lacv;->c:Ljava/lang/Object;

    .line 2
    .line 3
    monitor-enter v0

    .line 4
    :try_start_0
    invoke-virtual {p0}, Lacv;->i()Z

    .line 5
    .line 6
    .line 7
    move-result v1
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 8
    if-eqz v1, :cond_0

    .line 9
    .line 10
    monitor-exit v0

    .line 11
    goto :goto_0

    .line 12
    :cond_0
    :try_start_1
    iput-object p1, p0, Lacv;->w:Ljava/util/Map;

    .line 13
    .line 14
    iget-object p0, p0, Lacv;->f:Laff;
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 15
    .line 16
    monitor-exit v0

    .line 17
    if-eqz p0, :cond_1

    .line 18
    .line 19
    invoke-virtual {p0, p1}, Laff;->j(Ljava/util/Map;)V

    .line 20
    .line 21
    .line 22
    :cond_1
    :goto_0
    return-void

    .line 23
    :catchall_0
    move-exception p0

    .line 24
    monitor-exit v0

    .line 25
    throw p0
.end method

.method public final f()Ljava/lang/String;
    .locals 0

    .line 1
    iget-object p0, p0, Lacv;->o:Lzb;

    .line 2
    .line 3
    iget-object p0, p0, Lzb;->a:Ljava/lang/String;

    .line 4
    .line 5
    return-object p0
.end method

.method public final g()V
    .locals 17

    .line 1
    move-object/from16 v0, p0

    .line 2
    .line 3
    invoke-virtual {v0}, Lacv;->i()Z

    .line 4
    .line 5
    .line 6
    move-result v1

    .line 7
    if-eqz v1, :cond_0

    .line 8
    .line 9
    const-string v1, "Ignoring start(): "

    .line 10
    .line 11
    const-string v2, " is already closed"

    .line 12
    .line 13
    invoke-static {v0, v1, v2}, La;->ce(Ljava/lang/Object;Ljava/lang/String;Ljava/lang/String;)Ljava/lang/String;

    .line 14
    .line 15
    .line 16
    move-result-object v0

    .line 17
    const-string v1, "CXCP"

    .line 18
    .line 19
    invoke-static {v1, v0}, Landroid/util/Log;->i(Ljava/lang/String;Ljava/lang/String;)I

    .line 20
    .line 21
    .line 22
    return-void

    .line 23
    :cond_0
    iget-object v1, v0, Lacv;->l:Ljz;

    .line 24
    .line 25
    sget-object v2, Lyt;->a:Lyt;

    .line 26
    .line 27
    invoke-static {v1, v2}, Lacyo;->k(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 28
    .line 29
    .line 30
    move-result v1

    .line 31
    if-eqz v1, :cond_1

    .line 32
    .line 33
    const-string v1, "Ignoring start(): "

    .line 34
    .line 35
    const-string v2, " is already started"

    .line 36
    .line 37
    invoke-static {v0, v1, v2}, La;->ce(Ljava/lang/Object;Ljava/lang/String;Ljava/lang/String;)Ljava/lang/String;

    .line 38
    .line 39
    .line 40
    move-result-object v0

    .line 41
    const-string v1, "CXCP"

    .line 42
    .line 43
    invoke-static {v1, v0}, Landroid/util/Log;->w(Ljava/lang/String;Ljava/lang/String;)I

    .line 44
    .line 45
    .line 46
    return-void

    .line 47
    :cond_1
    iget-object v1, v0, Lacv;->q:Laeh;

    .line 48
    .line 49
    iget-object v2, v0, Lacv;->n:Lzf;

    .line 50
    .line 51
    iget-object v3, v1, Laeh;->a:Ljava/lang/Object;

    .line 52
    .line 53
    monitor-enter v3

    .line 54
    :try_start_0
    iget-object v1, v1, Laeh;->f:Ljava/lang/Object;

    .line 55
    .line 56
    invoke-interface {v1, v2}, Ljava/util/Set;->add(Ljava/lang/Object;)Z
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 57
    .line 58
    .line 59
    monitor-exit v3

    .line 60
    const/4 v1, 0x0

    .line 61
    iput-object v1, v0, Lacv;->e:Lza;

    .line 62
    .line 63
    iget-object v2, v0, Lacv;->o:Lzb;

    .line 64
    .line 65
    new-instance v3, Laju;

    .line 66
    .line 67
    iget-object v4, v2, Lzb;->a:Ljava/lang/String;

    .line 68
    .line 69
    invoke-direct {v3, v4}, Laju;-><init>(Ljava/lang/String;)V

    .line 70
    .line 71
    .line 72
    invoke-static {v3}, Lzws;->S(Ljava/lang/Object;)Ljava/util/Set;

    .line 73
    .line 74
    .line 75
    move-result-object v3

    .line 76
    iget-object v5, v0, Lacv;->A:Laee;

    .line 77
    .line 78
    new-instance v6, Laju;

    .line 79
    .line 80
    invoke-direct {v6, v4}, Laju;-><init>(Ljava/lang/String;)V

    .line 81
    .line 82
    .line 83
    invoke-static {v3, v6}, Lzws;->V(Ljava/util/Set;Ljava/lang/Object;)Ljava/util/Set;

    .line 84
    .line 85
    .line 86
    move-result-object v3

    .line 87
    invoke-static {v3}, Lzws;->bd(Ljava/lang/Iterable;)Ljava/util/List;

    .line 88
    .line 89
    .line 90
    move-result-object v3

    .line 91
    iget-object v7, v0, Lacv;->B:Lahy;

    .line 92
    .line 93
    new-instance v6, Ltc;

    .line 94
    .line 95
    const/16 v8, 0x13

    .line 96
    .line 97
    invoke-direct {v6, v0, v8}, Ltc;-><init>(Ljava/lang/Object;I)V

    .line 98
    .line 99
    .line 100
    const-string v8, "cameraId"

    .line 101
    .line 102
    invoke-static {v4, v8}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 103
    .line 104
    .line 105
    const-string v8, "sharedCameraIds"

    .line 106
    .line 107
    invoke-static {v3, v8}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 108
    .line 109
    .line 110
    new-instance v8, Laga;

    .line 111
    .line 112
    iget-object v9, v5, Laee;->a:Ladci;

    .line 113
    .line 114
    invoke-direct {v8, v4, v7, v9}, Laga;-><init>(Ljava/lang/String;Lahy;Ladci;)V

    .line 115
    .line 116
    .line 117
    iget-object v5, v5, Laee;->c:Lagb;

    .line 118
    .line 119
    new-instance v9, Lafr;

    .line 120
    .line 121
    invoke-direct {v9, v8, v3, v7, v6}, Lafr;-><init>(Laga;Ljava/util/List;Lahy;Lacxs;)V

    .line 122
    .line 123
    .line 124
    invoke-virtual {v5, v9}, Lagb;->h(Ljava/lang/Object;)Z

    .line 125
    .line 126
    .line 127
    move-result v3

    .line 128
    const/4 v5, 0x0

    .line 129
    const/16 v6, 0xc

    .line 130
    .line 131
    if-nez v3, :cond_2

    .line 132
    .line 133
    invoke-static {v4}, Laju;->a(Ljava/lang/String;)Ljava/lang/String;

    .line 134
    .line 135
    .line 136
    move-result-object v3

    .line 137
    new-instance v4, Ljava/lang/StringBuilder;

    .line 138
    .line 139
    const-string v8, "Camera open request failed for "

    .line 140
    .line 141
    invoke-direct {v4, v8}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    .line 142
    .line 143
    .line 144
    invoke-virtual {v4, v3}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 145
    .line 146
    .line 147
    const/16 v3, 0x21

    .line 148
    .line 149
    invoke-virtual {v4, v3}, Ljava/lang/StringBuilder;->append(C)Ljava/lang/StringBuilder;

    .line 150
    .line 151
    .line 152
    invoke-virtual {v4}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 153
    .line 154
    .line 155
    move-result-object v3

    .line 156
    const-string v4, "CXCP"

    .line 157
    .line 158
    invoke-static {v4, v3}, Landroid/util/Log;->e(Ljava/lang/String;Ljava/lang/String;)I

    .line 159
    .line 160
    .line 161
    new-instance v3, Laaf;

    .line 162
    .line 163
    invoke-direct {v3, v6, v5}, Laaf;-><init>(IZ)V

    .line 164
    .line 165
    .line 166
    invoke-virtual {v7, v3}, Lahy;->b(Laaf;)V

    .line 167
    .line 168
    .line 169
    move-object v8, v1

    .line 170
    :cond_2
    if-nez v8, :cond_3

    .line 171
    .line 172
    const-string v1, "Failed to start "

    .line 173
    .line 174
    const-string v2, ": Open request submission failed"

    .line 175
    .line 176
    invoke-static {v0, v1, v2}, La;->ce(Ljava/lang/Object;Ljava/lang/String;Ljava/lang/String;)Ljava/lang/String;

    .line 177
    .line 178
    .line 179
    move-result-object v0

    .line 180
    const-string v1, "CXCP"

    .line 181
    .line 182
    invoke-static {v1, v0}, Landroid/util/Log;->e(Ljava/lang/String;Ljava/lang/String;)I

    .line 183
    .line 184
    .line 185
    goto :goto_0

    .line 186
    :cond_3
    iget-object v3, v0, Lacv;->j:Laga;

    .line 187
    .line 188
    if-nez v3, :cond_7

    .line 189
    .line 190
    iget-object v3, v0, Lacv;->f:Laff;

    .line 191
    .line 192
    if-nez v3, :cond_6

    .line 193
    .line 194
    iput-object v8, v0, Lacv;->j:Laga;

    .line 195
    .line 196
    iget-object v8, v0, Lacv;->t:Laez;

    .line 197
    .line 198
    iget-object v9, v0, Lacv;->F:Lmbk;

    .line 199
    .line 200
    iget-object v10, v0, Lacv;->s:Lzw;

    .line 201
    .line 202
    iget-object v11, v0, Lacv;->C:Lagq;

    .line 203
    .line 204
    iget-object v12, v2, Lzb;->n:Lzd;

    .line 205
    .line 206
    iget-object v13, v0, Lacv;->r:Laih;

    .line 207
    .line 208
    iget-object v14, v0, Lacv;->G:Ljz;

    .line 209
    .line 210
    iget-object v15, v0, Lacv;->D:Lzpm;

    .line 211
    .line 212
    iget-object v2, v0, Lacv;->b:Ladci;

    .line 213
    .line 214
    move v3, v6

    .line 215
    new-instance v6, Laff;

    .line 216
    .line 217
    move-object/from16 v16, v2

    .line 218
    .line 219
    invoke-direct/range {v6 .. v16}, Laff;-><init>(Lahy;Laez;Lmbk;Lzw;Lagq;Lzd;Labl;Ljz;Lzpm;Ladci;)V

    .line 220
    .line 221
    .line 222
    iput-object v6, v0, Lacv;->f:Laff;

    .line 223
    .line 224
    iget-object v4, v0, Lacv;->w:Ljava/util/Map;

    .line 225
    .line 226
    if-eqz v4, :cond_4

    .line 227
    .line 228
    invoke-virtual {v6, v4}, Laff;->j(Ljava/util/Map;)V

    .line 229
    .line 230
    .line 231
    :cond_4
    sget-object v4, Lyt;->a:Lyt;

    .line 232
    .line 233
    iput-object v4, v0, Lacv;->l:Ljz;

    .line 234
    .line 235
    invoke-virtual {v0}, Ljava/lang/Object;->toString()Ljava/lang/String;

    .line 236
    .line 237
    .line 238
    iget-object v4, v0, Lacv;->x:Ladds;

    .line 239
    .line 240
    if-eqz v4, :cond_5

    .line 241
    .line 242
    invoke-interface {v4, v1}, Ladds;->t(Ljava/util/concurrent/CancellationException;)V

    .line 243
    .line 244
    .line 245
    :cond_5
    new-instance v4, Lpi;

    .line 246
    .line 247
    invoke-direct {v4, v0, v1, v3, v1}, Lpi;-><init>(Lacv;Lacvx;I[C)V

    .line 248
    .line 249
    .line 250
    const/4 v3, 0x3

    .line 251
    invoke-static {v2, v1, v5, v4, v3}, Lacyz;->n(Ladci;Lacwc;ILacxw;I)Ladds;

    .line 252
    .line 253
    .line 254
    move-result-object v1

    .line 255
    iput-object v1, v0, Lacv;->x:Ladds;

    .line 256
    .line 257
    :goto_0
    return-void

    .line 258
    :cond_6
    new-instance v0, Ljava/lang/IllegalStateException;

    .line 259
    .line 260
    const-string v1, "Check failed."

    .line 261
    .line 262
    invoke-direct {v0, v1}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 263
    .line 264
    .line 265
    throw v0

    .line 266
    :cond_7
    new-instance v0, Ljava/lang/IllegalStateException;

    .line 267
    .line 268
    const-string v1, "Check failed."

    .line 269
    .line 270
    invoke-direct {v0, v1}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 271
    .line 272
    .line 273
    throw v0

    .line 274
    :catchall_0
    move-exception v0

    .line 275
    monitor-exit v3

    .line 276
    throw v0
.end method

.method public final h()V
    .locals 11

    .line 1
    invoke-static {}, Landroid/os/SystemClock;->elapsedRealtimeNanos()J

    .line 2
    .line 3
    .line 4
    move-result-wide v0

    .line 5
    iget-object v2, p0, Lacv;->l:Ljz;

    .line 6
    .line 7
    iget-object v3, p0, Lacv;->e:Lza;

    .line 8
    .line 9
    iget-object v4, p0, Lacv;->E:Lagq;

    .line 10
    .line 11
    iget-object v5, p0, Lacv;->u:Lagx;

    .line 12
    .line 13
    const-string v6, "controllerState"

    .line 14
    .line 15
    invoke-static {v2, v6}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 16
    .line 17
    .line 18
    const-string v6, "cameraAvailability"

    .line 19
    .line 20
    invoke-static {v4, v6}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 21
    .line 22
    .line 23
    instance-of v4, v4, Laim;

    .line 24
    .line 25
    const/4 v6, 0x3

    .line 26
    const/4 v7, 0x1

    .line 27
    const/4 v8, 0x0

    .line 28
    if-eqz v4, :cond_1

    .line 29
    .line 30
    if-eqz v3, :cond_0

    .line 31
    .line 32
    iget v4, v3, Lza;->a:I

    .line 33
    .line 34
    invoke-static {v4, v6}, Lrfl;->T(II)Z

    .line 35
    .line 36
    .line 37
    move-result v4

    .line 38
    if-nez v4, :cond_1

    .line 39
    .line 40
    :cond_0
    move v4, v7

    .line 41
    goto :goto_0

    .line 42
    :cond_1
    move v4, v8

    .line 43
    :goto_0
    if-eqz v5, :cond_2

    .line 44
    .line 45
    sget v9, Ladba;->b:I

    .line 46
    .line 47
    iget-wide v9, v5, Lagx;->a:J

    .line 48
    .line 49
    sub-long/2addr v0, v9

    .line 50
    sget-object v5, Ladbc;->a:Ladbc;

    .line 51
    .line 52
    invoke-static {v0, v1, v5}, Lacyo;->N(JLadbc;)J

    .line 53
    .line 54
    .line 55
    move-result-wide v0

    .line 56
    sget-wide v9, Lacv;->a:J

    .line 57
    .line 58
    invoke-static {v0, v1, v9, v10}, Ladba;->b(JJ)I

    .line 59
    .line 60
    .line 61
    move-result v0

    .line 62
    if-lez v0, :cond_3

    .line 63
    .line 64
    :cond_2
    move v7, v8

    .line 65
    :cond_3
    sget-object v0, Lyr;->a:Lyr;

    .line 66
    .line 67
    invoke-static {v2, v0}, Lacyo;->k(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 68
    .line 69
    .line 70
    move-result v0

    .line 71
    if-eqz v0, :cond_4

    .line 72
    .line 73
    if-nez v4, :cond_5

    .line 74
    .line 75
    if-nez v7, :cond_5

    .line 76
    .line 77
    sget v0, Landroid/os/Build$VERSION;->SDK_INT:I

    .line 78
    .line 79
    const/16 v1, 0x1d

    .line 80
    .line 81
    if-lt v0, v1, :cond_8

    .line 82
    .line 83
    const/16 v1, 0x21

    .line 84
    .line 85
    if-lt v0, v1, :cond_5

    .line 86
    .line 87
    goto :goto_2

    .line 88
    :cond_4
    sget-object v0, Lys;->a:Lys;

    .line 89
    .line 90
    invoke-static {v2, v0}, Lacyo;->k(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 91
    .line 92
    .line 93
    move-result v0

    .line 94
    if-eqz v0, :cond_8

    .line 95
    .line 96
    if-eqz v4, :cond_8

    .line 97
    .line 98
    if-eqz v3, :cond_5

    .line 99
    .line 100
    iget v0, v3, Lza;->a:I

    .line 101
    .line 102
    const/16 v1, 0x9

    .line 103
    .line 104
    invoke-static {v0, v1}, Lrfl;->T(II)Z

    .line 105
    .line 106
    .line 107
    move-result v0

    .line 108
    if-nez v0, :cond_8

    .line 109
    .line 110
    iget v0, v3, Lza;->a:I

    .line 111
    .line 112
    const/16 v1, 0x8

    .line 113
    .line 114
    invoke-static {v0, v1}, Lrfl;->T(II)Z

    .line 115
    .line 116
    .line 117
    move-result v0

    .line 118
    if-nez v0, :cond_8

    .line 119
    .line 120
    :cond_5
    iget-object v0, p0, Lacv;->o:Lzb;

    .line 121
    .line 122
    iget-object v0, v0, Lzb;->n:Lzd;

    .line 123
    .line 124
    iget-boolean v0, v0, Lzd;->e:Z

    .line 125
    .line 126
    if-eqz v0, :cond_6

    .line 127
    .line 128
    sget-wide v0, Lacv;->m:J

    .line 129
    .line 130
    goto :goto_1

    .line 131
    :cond_6
    sget v0, Ladba;->b:I

    .line 132
    .line 133
    sget-object v0, Ladbc;->c:Ladbc;

    .line 134
    .line 135
    invoke-static {v8, v0}, Lacyo;->M(ILadbc;)J

    .line 136
    .line 137
    .line 138
    move-result-wide v0

    .line 139
    :goto_1
    move-wide v1, v0

    .line 140
    iget-object v0, p0, Lacv;->v:Ladds;

    .line 141
    .line 142
    const/4 v7, 0x0

    .line 143
    if-eqz v0, :cond_7

    .line 144
    .line 145
    invoke-interface {v0, v7}, Ladds;->t(Ljava/util/concurrent/CancellationException;)V

    .line 146
    .line 147
    .line 148
    :cond_7
    iget-object v9, p0, Lacv;->b:Ladci;

    .line 149
    .line 150
    new-instance v0, Lvf;

    .line 151
    .line 152
    const/4 v4, 0x0

    .line 153
    const/4 v5, 0x3

    .line 154
    move-object v3, p0

    .line 155
    invoke-direct/range {v0 .. v5}, Lvf;-><init>(JLacv;Lacvx;I)V

    .line 156
    .line 157
    .line 158
    invoke-static {v9, v7, v8, v0, v6}, Lacyz;->n(Ladci;Lacwc;ILacxw;I)Ladds;

    .line 159
    .line 160
    .line 161
    move-result-object p0

    .line 162
    iput-object p0, v3, Lacv;->v:Ladds;

    .line 163
    .line 164
    :cond_8
    :goto_2
    return-void
.end method

.method public final i()Z
    .locals 2

    .line 1
    iget-object v0, p0, Lacv;->l:Ljz;

    .line 2
    .line 3
    sget-object v1, Lyq;->a:Lyq;

    .line 4
    .line 5
    invoke-static {v0, v1}, Lacyo;->k(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 6
    .line 7
    .line 8
    move-result v0

    .line 9
    if-nez v0, :cond_0

    .line 10
    .line 11
    iget-object p0, p0, Lacv;->l:Ljz;

    .line 12
    .line 13
    sget-object v0, Lyp;->a:Lyp;

    .line 14
    .line 15
    invoke-static {p0, v0}, Lacyo;->k(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 16
    .line 17
    .line 18
    move-result p0

    .line 19
    if-nez p0, :cond_0

    .line 20
    .line 21
    const/4 p0, 0x0

    .line 22
    goto :goto_0

    .line 23
    :cond_0
    const/4 p0, 0x1

    .line 24
    :goto_0
    return p0
.end method

.method public final j(Laff;Laga;)V
    .locals 8

    .line 1
    iget-object v0, p0, Lacv;->q:Laeh;

    .line 2
    .line 3
    iget-object v1, v0, Laeh;->a:Ljava/lang/Object;

    .line 4
    .line 5
    iget-object v2, p0, Lacv;->n:Lzf;

    .line 6
    .line 7
    monitor-enter v1

    .line 8
    :try_start_0
    iget-object v3, v0, Laeh;->f:Ljava/lang/Object;

    .line 9
    .line 10
    invoke-interface {v3, v2}, Ljava/util/Set;->remove(Ljava/lang/Object;)Z

    .line 11
    .line 12
    .line 13
    invoke-interface {v3}, Ljava/util/Set;->isEmpty()Z

    .line 14
    .line 15
    .line 16
    move-result v2

    .line 17
    const/4 v3, 0x3

    .line 18
    const/4 v4, 0x0

    .line 19
    const/4 v5, 0x0

    .line 20
    if-eqz v2, :cond_0

    .line 21
    .line 22
    iget-object v2, v0, Laeh;->e:Ljava/lang/Object;

    .line 23
    .line 24
    invoke-interface {v2}, Ljava/util/Set;->isEmpty()Z

    .line 25
    .line 26
    .line 27
    move-result v2

    .line 28
    if-eqz v2, :cond_0

    .line 29
    .line 30
    iget-object v2, v0, Laeh;->d:Ljava/lang/Object;

    .line 31
    .line 32
    check-cast v2, Lzpm;

    .line 33
    .line 34
    iget-object v2, v2, Lzpm;->g:Ljava/lang/Object;

    .line 35
    .line 36
    new-instance v6, Lvj;

    .line 37
    .line 38
    const/4 v7, 0x2

    .line 39
    invoke-direct {v6, v0, v5, v7}, Lvj;-><init>(Laeh;Lacvx;I)V

    .line 40
    .line 41
    .line 42
    invoke-static {v2, v5, v4, v6, v3}, Lacyz;->n(Ladci;Lacwc;ILacxw;I)Ladds;
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 43
    .line 44
    .line 45
    :cond_0
    monitor-exit v1

    .line 46
    iget-object v0, p0, Lacv;->b:Ladci;

    .line 47
    .line 48
    new-instance v1, Lqk;

    .line 49
    .line 50
    const/4 v2, 0x6

    .line 51
    invoke-direct {v1, p1, p2, v5, v2}, Lqk;-><init>(Laff;Laga;Lacvx;I)V

    .line 52
    .line 53
    .line 54
    invoke-static {v0, v5, v4, v1, v3}, Lacyz;->n(Ladci;Lacwc;ILacxw;I)Ladds;

    .line 55
    .line 56
    .line 57
    move-result-object p1

    .line 58
    iget-object p2, p0, Lacv;->l:Ljz;

    .line 59
    .line 60
    sget-object v0, Lyq;->a:Lyq;

    .line 61
    .line 62
    invoke-static {p2, v0}, Lacyo;->k(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 63
    .line 64
    .line 65
    move-result p2

    .line 66
    if-eqz p2, :cond_1

    .line 67
    .line 68
    new-instance p2, Ltc;

    .line 69
    .line 70
    const/16 v0, 0x12

    .line 71
    .line 72
    invoke-direct {p2, p0, v0}, Ltc;-><init>(Ljava/lang/Object;I)V

    .line 73
    .line 74
    .line 75
    invoke-interface {p1, p2}, Ladds;->z(Lacxs;)V

    .line 76
    .line 77
    .line 78
    :cond_1
    return-void

    .line 79
    :catchall_0
    move-exception p0

    .line 80
    monitor-exit v1

    .line 81
    throw p0
.end method

.method public final k(Lagq;)V
    .locals 3

    .line 1
    iget-object v0, p0, Lacv;->c:Ljava/lang/Object;

    .line 2
    .line 3
    monitor-enter v0

    .line 4
    :try_start_0
    invoke-virtual {p0}, Lacv;->i()Z

    .line 5
    .line 6
    .line 7
    move-result v1

    .line 8
    if-nez v1, :cond_3

    .line 9
    .line 10
    instance-of v1, p1, Laim;

    .line 11
    .line 12
    if-eqz v1, :cond_0

    .line 13
    .line 14
    iput-object p1, p0, Lacv;->E:Lagq;

    .line 15
    .line 16
    goto :goto_0

    .line 17
    :cond_0
    instance-of v1, p1, Laio;

    .line 18
    .line 19
    if-eqz v1, :cond_1

    .line 20
    .line 21
    iput-object p1, p0, Lacv;->E:Lagq;

    .line 22
    .line 23
    goto :goto_0

    .line 24
    :cond_1
    instance-of p1, p1, Lain;

    .line 25
    .line 26
    if-eqz p1, :cond_2

    .line 27
    .line 28
    invoke-static {}, Landroid/os/SystemClock;->elapsedRealtimeNanos()J

    .line 29
    .line 30
    .line 31
    move-result-wide v1

    .line 32
    new-instance p1, Lagx;

    .line 33
    .line 34
    invoke-direct {p1, v1, v2}, Lagx;-><init>(J)V

    .line 35
    .line 36
    .line 37
    iput-object p1, p0, Lacv;->u:Lagx;

    .line 38
    .line 39
    :cond_2
    :goto_0
    invoke-virtual {p0}, Lacv;->h()V
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 40
    .line 41
    .line 42
    :cond_3
    monitor-exit v0

    .line 43
    return-void

    .line 44
    :catchall_0
    move-exception p0

    .line 45
    monitor-exit v0

    .line 46
    throw p0
.end method

.method public final toString()Ljava/lang/String;
    .locals 2

    .line 1
    new-instance v0, Ljava/lang/StringBuilder;

    .line 2
    .line 3
    const-string v1, "Camera2CameraController("

    .line 4
    .line 5
    invoke-direct {v0, v1}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    .line 6
    .line 7
    .line 8
    iget-object p0, p0, Lacv;->n:Lzf;

    .line 9
    .line 10
    invoke-virtual {v0, p0}, Ljava/lang/StringBuilder;->append(Ljava/lang/Object;)Ljava/lang/StringBuilder;

    .line 11
    .line 12
    .line 13
    const/16 p0, 0x29

    .line 14
    .line 15
    invoke-virtual {v0, p0}, Ljava/lang/StringBuilder;->append(C)Ljava/lang/StringBuilder;

    .line 16
    .line 17
    .line 18
    invoke-virtual {v0}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 19
    .line 20
    .line 21
    move-result-object p0

    .line 22
    return-object p0
.end method
