.class public final Laxc;
.super Ljava/lang/Object;
.source "PG"


# instance fields
.field public final a:Lawr;

.field public final b:Laqf;

.field public final c:Laqf;

.field public d:Laxb;

.field public e:Laxa;

.field public final f:Ljava/lang/String;


# direct methods
.method public constructor <init>(Laqf;Laqf;Lawr;)V
    .locals 0

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Laxc;->b:Laqf;

    .line 5
    .line 6
    iput-object p2, p0, Laxc;->c:Laqf;

    .line 7
    .line 8
    iput-object p3, p0, Laxc;->a:Lawr;

    .line 9
    .line 10
    const-string p1, "StreamSharing"

    .line 11
    .line 12
    iput-object p1, p0, Laxc;->f:Ljava/lang/String;

    .line 13
    .line 14
    return-void
.end method


# virtual methods
.method public final a(Laqf;Laqf;Lawp;Lawp;Ljava/util/Map$Entry;)V
    .locals 17

    .line 1
    move-object/from16 v0, p3

    .line 2
    .line 3
    move-object/from16 v1, p4

    .line 4
    .line 5
    invoke-interface/range {p5 .. p5}, Ljava/util/Map$Entry;->getValue()Ljava/lang/Object;

    .line 6
    .line 7
    .line 8
    move-result-object v2

    .line 9
    check-cast v2, Lawp;

    .line 10
    .line 11
    invoke-static {v2}, Ljava/util/Objects;->toString(Ljava/lang/Object;)Ljava/lang/String;

    .line 12
    .line 13
    .line 14
    const-string v3, "DualSurfaceProcessorNode"

    .line 15
    .line 16
    const/4 v4, 0x3

    .line 17
    invoke-static {v3, v4}, Lamq;->f(Ljava/lang/String;I)Z

    .line 18
    .line 19
    .line 20
    invoke-interface/range {p5 .. p5}, Ljava/util/Map$Entry;->getKey()Ljava/lang/Object;

    .line 21
    .line 22
    .line 23
    move-result-object v3

    .line 24
    check-cast v3, Lawv;

    .line 25
    .line 26
    iget-object v3, v3, Lawv;->a:Laxi;

    .line 27
    .line 28
    iget-object v5, v3, Laxi;->c:Landroid/graphics/Rect;

    .line 29
    .line 30
    invoke-interface/range {p5 .. p5}, Ljava/util/Map$Entry;->getKey()Ljava/lang/Object;

    .line 31
    .line 32
    .line 33
    move-result-object v3

    .line 34
    check-cast v3, Lawv;

    .line 35
    .line 36
    iget-object v3, v3, Lawv;->a:Laxi;

    .line 37
    .line 38
    iget v7, v3, Laxi;->e:I

    .line 39
    .line 40
    invoke-interface/range {p5 .. p5}, Ljava/util/Map$Entry;->getKey()Ljava/lang/Object;

    .line 41
    .line 42
    .line 43
    move-result-object v3

    .line 44
    check-cast v3, Lawv;

    .line 45
    .line 46
    iget-object v3, v3, Lawv;->a:Laxi;

    .line 47
    .line 48
    iget-boolean v8, v3, Laxi;->f:Z

    .line 49
    .line 50
    iget-boolean v3, v0, Lawp;->c:Z

    .line 51
    .line 52
    const/4 v9, 0x0

    .line 53
    const/4 v10, 0x1

    .line 54
    if-eq v10, v3, :cond_0

    .line 55
    .line 56
    move-object v6, v9

    .line 57
    goto :goto_0

    .line 58
    :cond_0
    move-object/from16 v6, p1

    .line 59
    .line 60
    :goto_0
    iget-object v0, v0, Lawp;->g:Lasz;

    .line 61
    .line 62
    new-instance v3, Lani;

    .line 63
    .line 64
    iget-object v4, v0, Lasz;->b:Landroid/util/Size;

    .line 65
    .line 66
    invoke-direct/range {v3 .. v8}, Lani;-><init>(Landroid/util/Size;Landroid/graphics/Rect;Laqf;IZ)V

    .line 67
    .line 68
    .line 69
    invoke-interface/range {p5 .. p5}, Ljava/util/Map$Entry;->getKey()Ljava/lang/Object;

    .line 70
    .line 71
    .line 72
    move-result-object v0

    .line 73
    check-cast v0, Lawv;

    .line 74
    .line 75
    iget-object v0, v0, Lawv;->b:Laxi;

    .line 76
    .line 77
    iget-object v13, v0, Laxi;->c:Landroid/graphics/Rect;

    .line 78
    .line 79
    invoke-interface/range {p5 .. p5}, Ljava/util/Map$Entry;->getKey()Ljava/lang/Object;

    .line 80
    .line 81
    .line 82
    move-result-object v0

    .line 83
    check-cast v0, Lawv;

    .line 84
    .line 85
    iget-object v0, v0, Lawv;->b:Laxi;

    .line 86
    .line 87
    iget v15, v0, Laxi;->e:I

    .line 88
    .line 89
    invoke-interface/range {p5 .. p5}, Ljava/util/Map$Entry;->getKey()Ljava/lang/Object;

    .line 90
    .line 91
    .line 92
    move-result-object v0

    .line 93
    check-cast v0, Lawv;

    .line 94
    .line 95
    iget-object v0, v0, Lawv;->b:Laxi;

    .line 96
    .line 97
    iget-boolean v0, v0, Laxi;->f:Z

    .line 98
    .line 99
    iget-object v4, v1, Lawp;->g:Lasz;

    .line 100
    .line 101
    iget-boolean v1, v1, Lawp;->c:Z

    .line 102
    .line 103
    if-eq v10, v1, :cond_1

    .line 104
    .line 105
    move-object v14, v9

    .line 106
    goto :goto_1

    .line 107
    :cond_1
    move-object/from16 v14, p2

    .line 108
    .line 109
    :goto_1
    iget-object v12, v4, Lasz;->b:Landroid/util/Size;

    .line 110
    .line 111
    new-instance v11, Lani;

    .line 112
    .line 113
    move/from16 v16, v0

    .line 114
    .line 115
    invoke-direct/range {v11 .. v16}, Lani;-><init>(Landroid/util/Size;Landroid/graphics/Rect;Laqf;IZ)V

    .line 116
    .line 117
    .line 118
    invoke-interface/range {p5 .. p5}, Ljava/util/Map$Entry;->getKey()Ljava/lang/Object;

    .line 119
    .line 120
    .line 121
    move-result-object v0

    .line 122
    check-cast v0, Lawv;

    .line 123
    .line 124
    iget-object v0, v0, Lawv;->a:Laxi;

    .line 125
    .line 126
    iget v0, v0, Laxi;->b:I

    .line 127
    .line 128
    invoke-virtual {v2, v0, v3, v11}, Lawp;->b(ILani;Lani;)Lycb;

    .line 129
    .line 130
    .line 131
    move-result-object v0

    .line 132
    new-instance v1, Lanl;

    .line 133
    .line 134
    const/4 v3, 0x5

    .line 135
    move-object/from16 v4, p0

    .line 136
    .line 137
    invoke-direct {v1, v4, v2, v3}, Lanl;-><init>(Ljava/lang/Object;Ljava/lang/Object;I)V

    .line 138
    .line 139
    .line 140
    invoke-static {}, Laus;->a()Ljava/util/concurrent/ScheduledExecutorService;

    .line 141
    .line 142
    .line 143
    move-result-object v2

    .line 144
    invoke-static {v0, v1, v2}, Laus;->t(Lycb;Lauw;Ljava/util/concurrent/Executor;)V

    .line 145
    .line 146
    .line 147
    return-void
.end method

.method public final b(Laqf;Lawp;Z)V
    .locals 1

    .line 1
    invoke-virtual {p2, p1, p3}, Lawp;->a(Laqf;Z)Lanq;

    .line 2
    .line 3
    .line 4
    move-result-object p1

    .line 5
    :try_start_0
    iget-object p0, p0, Laxc;->a:Lawr;

    .line 6
    .line 7
    move-object p2, p0

    .line 8
    check-cast p2, Lawz;

    .line 9
    .line 10
    iget-object p2, p2, Lawz;->g:Ljava/util/concurrent/atomic/AtomicBoolean;

    .line 11
    .line 12
    invoke-virtual {p2}, Ljava/util/concurrent/atomic/AtomicBoolean;->get()Z

    .line 13
    .line 14
    .line 15
    move-result p2

    .line 16
    if-eqz p2, :cond_0

    .line 17
    .line 18
    invoke-virtual {p1}, Lanq;->e()Z

    .line 19
    .line 20
    .line 21
    goto :goto_0

    .line 22
    :cond_0
    new-instance p2, Laqg;

    .line 23
    .line 24
    const/16 p3, 0xd

    .line 25
    .line 26
    const/4 v0, 0x0

    .line 27
    invoke-direct {p2, p0, p1, p3, v0}, Laqg;-><init>(Ljava/lang/Object;Ljava/lang/Object;I[B)V

    .line 28
    .line 29
    .line 30
    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 31
    .line 32
    .line 33
    new-instance p3, Lawn;

    .line 34
    .line 35
    const/4 v0, 0x6

    .line 36
    invoke-direct {p3, p1, v0}, Lawn;-><init>(Ljava/lang/Object;I)V

    .line 37
    .line 38
    .line 39
    check-cast p0, Lawz;

    .line 40
    .line 41
    invoke-virtual {p0, p2, p3}, Lawz;->c(Ljava/lang/Runnable;Ljava/lang/Runnable;)V
    :try_end_0
    .catch Lamy; {:try_start_0 .. :try_end_0} :catch_0

    .line 42
    .line 43
    .line 44
    goto :goto_0

    .line 45
    :catch_0
    move-exception p0

    .line 46
    const-string p1, "DualSurfaceProcessorNode"

    .line 47
    .line 48
    const-string p2, "Failed to send SurfaceRequest to SurfaceProcessor."

    .line 49
    .line 50
    invoke-static {p1, p2, p0}, Lamq;->b(Ljava/lang/String;Ljava/lang/String;Ljava/lang/Throwable;)V

    .line 51
    .line 52
    .line 53
    :goto_0
    return-void
.end method
