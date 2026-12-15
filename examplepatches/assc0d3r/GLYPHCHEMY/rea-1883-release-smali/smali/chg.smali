.class public final Lchg;
.super Ljava/lang/Object;
.source "PG"


# instance fields
.field public final a:Lchi;

.field public final b:Lcij;

.field public final c:Ljava/util/List;

.field public final d:Lcld;

.field public e:Lckz;

.field public final f:Lcjp;


# direct methods
.method public constructor <init>(Lchi;Lacxs;Lacxw;)V
    .locals 22

    .line 1
    move-object/from16 v0, p0

    .line 2
    .line 3
    move-object/from16 v1, p1

    .line 4
    .line 5
    invoke-direct {v0}, Ljava/lang/Object;-><init>()V

    .line 6
    .line 7
    .line 8
    iput-object v1, v0, Lchg;->a:Lchi;

    .line 9
    .line 10
    new-instance v2, Lchy;

    .line 11
    .line 12
    invoke-direct {v2}, Lchy;-><init>()V

    .line 13
    .line 14
    .line 15
    iput-object v2, v0, Lchg;->b:Lcij;

    .line 16
    .line 17
    iget-object v2, v1, Lchi;->d:Ljava/util/List;

    .line 18
    .line 19
    iput-object v2, v0, Lchg;->c:Ljava/util/List;

    .line 20
    .line 21
    new-instance v2, Ladp;

    .line 22
    .line 23
    const/16 v3, 0xb

    .line 24
    .line 25
    invoke-direct {v2, v0, v3}, Ladp;-><init>(Ljava/lang/Object;I)V

    .line 26
    .line 27
    .line 28
    iget-object v3, v1, Lchi;->d:Ljava/util/List;

    .line 29
    .line 30
    new-instance v4, Lcia;

    .line 31
    .line 32
    invoke-direct {v4, v2}, Lcia;-><init>(Lacxs;)V

    .line 33
    .line 34
    .line 35
    invoke-static {v3, v4}, Lzws;->aX(Ljava/util/Collection;Ljava/lang/Object;)Ljava/util/List;

    .line 36
    .line 37
    .line 38
    move-result-object v7

    .line 39
    iget-object v3, v1, Lchi;->a:Landroid/content/Context;

    .line 40
    .line 41
    iget-object v4, v1, Lchi;->b:Ljava/lang/String;

    .line 42
    .line 43
    iget-object v5, v1, Lchi;->c:Lclc;

    .line 44
    .line 45
    iget-object v6, v1, Lchi;->v:Llut;

    .line 46
    .line 47
    iget-boolean v8, v1, Lchi;->e:Z

    .line 48
    .line 49
    iget-object v9, v1, Lchi;->f:Lcic;

    .line 50
    .line 51
    iget-object v10, v1, Lchi;->g:Ljava/util/concurrent/Executor;

    .line 52
    .line 53
    iget-object v11, v1, Lchi;->h:Ljava/util/concurrent/Executor;

    .line 54
    .line 55
    iget-boolean v12, v1, Lchi;->i:Z

    .line 56
    .line 57
    iget-boolean v13, v1, Lchi;->j:Z

    .line 58
    .line 59
    iget-object v14, v1, Lchi;->k:Ljava/util/Set;

    .line 60
    .line 61
    iget-object v15, v1, Lchi;->l:Ljava/io/File;

    .line 62
    .line 63
    iget-object v2, v1, Lchi;->m:Ljava/util/concurrent/Callable;

    .line 64
    .line 65
    move-object/from16 v16, v2

    .line 66
    .line 67
    iget-object v2, v1, Lchi;->n:Lcid;

    .line 68
    .line 69
    move-object/from16 v17, v2

    .line 70
    .line 71
    iget-object v2, v1, Lchi;->o:Ljava/util/List;

    .line 72
    .line 73
    move-object/from16 v18, v2

    .line 74
    .line 75
    iget-object v2, v1, Lchi;->p:Ljava/util/List;

    .line 76
    .line 77
    move-object/from16 v19, v2

    .line 78
    .line 79
    iget-boolean v2, v1, Lchi;->q:Z

    .line 80
    .line 81
    move/from16 v20, v2

    .line 82
    .line 83
    iget-object v2, v1, Lchi;->r:Lacwc;

    .line 84
    .line 85
    move-object/from16 v21, v2

    .line 86
    .line 87
    const-string v2, "context"

    .line 88
    .line 89
    invoke-static {v3, v2}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 90
    .line 91
    .line 92
    const-string v2, "journalMode"

    .line 93
    .line 94
    invoke-static {v9, v2}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 95
    .line 96
    .line 97
    new-instance v2, Lchi;

    .line 98
    .line 99
    invoke-direct/range {v2 .. v21}, Lchi;-><init>(Landroid/content/Context;Ljava/lang/String;Lclc;Llut;Ljava/util/List;ZLcic;Ljava/util/concurrent/Executor;Ljava/util/concurrent/Executor;ZZLjava/util/Set;Ljava/io/File;Ljava/util/concurrent/Callable;Lcid;Ljava/util/List;Ljava/util/List;ZLacwc;)V

    .line 100
    .line 101
    .line 102
    iget-boolean v3, v1, Lchi;->t:Z

    .line 103
    .line 104
    iput-boolean v3, v2, Lchi;->t:Z

    .line 105
    .line 106
    iget v3, v1, Lchi;->u:I

    .line 107
    .line 108
    iput v3, v2, Lchi;->u:I

    .line 109
    .line 110
    move-object/from16 v3, p2

    .line 111
    .line 112
    invoke-interface {v3, v2}, Lacxs;->a(Ljava/lang/Object;)Ljava/lang/Object;

    .line 113
    .line 114
    .line 115
    move-result-object v2

    .line 116
    check-cast v2, Lcld;

    .line 117
    .line 118
    iput-object v2, v0, Lchg;->d:Lcld;

    .line 119
    .line 120
    new-instance v3, Lcjp;

    .line 121
    .line 122
    new-instance v4, Llut;

    .line 123
    .line 124
    invoke-direct {v4, v2}, Llut;-><init>(Lcld;)V

    .line 125
    .line 126
    .line 127
    iget-object v1, v1, Lchi;->b:Ljava/lang/String;

    .line 128
    .line 129
    if-nez v1, :cond_0

    .line 130
    .line 131
    const-string v1, ":memory:"

    .line 132
    .line 133
    :cond_0
    move-object/from16 v2, p3

    .line 134
    .line 135
    invoke-direct {v3, v4, v1, v2}, Lcjp;-><init>(Llut;Ljava/lang/String;Lacxw;)V

    .line 136
    .line 137
    .line 138
    iput-object v3, v0, Lchg;->f:Lcjp;

    .line 139
    .line 140
    invoke-direct {v0}, Lchg;->b()V

    .line 141
    .line 142
    .line 143
    return-void
.end method

.method public constructor <init>(Lchi;Lcij;Lacxw;)V
    .locals 2

    .line 144
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iput-object p1, p0, Lchg;->a:Lchi;

    iput-object p2, p0, Lchg;->b:Lcij;

    iget-object v0, p1, Lchi;->d:Ljava/util/List;

    iput-object v0, p0, Lchg;->c:Ljava/util/List;

    iget-object v0, p1, Lchi;->a:Landroid/content/Context;

    invoke-static {v0}, Lcii;->C(Landroid/content/Context;)Lclb;

    move-result-object v0

    iget-object v1, p1, Lchi;->b:Ljava/lang/String;

    iput-object v1, v0, Lclb;->a:Ljava/lang/String;

    new-instance v1, Lchz;

    iget p2, p2, Lcij;->a:I

    invoke-direct {v1, p0, p2}, Lchz;-><init>(Lchg;I)V

    iput-object v1, v0, Lclb;->b:Lcla;

    .line 145
    invoke-virtual {v0}, Lclb;->a()Lqkp;

    move-result-object p2

    iget-object v0, p1, Lchi;->c:Lclc;

    .line 146
    invoke-interface {v0, p2}, Lclc;->a(Lqkp;)Lcld;

    move-result-object p2

    iput-object p2, p0, Lchg;->d:Lcld;

    new-instance v0, Lcjp;

    new-instance v1, Llut;

    .line 147
    invoke-direct {v1, p2}, Llut;-><init>(Lcld;)V

    iget-object p1, p1, Lchi;->b:Ljava/lang/String;

    if-nez p1, :cond_0

    const-string p1, ":memory:"

    :cond_0
    invoke-direct {v0, v1, p1, p3}, Lcjp;-><init>(Llut;Ljava/lang/String;Lacxw;)V

    iput-object v0, p0, Lchg;->f:Lcjp;

    .line 148
    invoke-direct {p0}, Lchg;->b()V

    return-void
.end method

.method private final b()V
    .locals 2

    .line 1
    sget-object v0, Lcic;->c:Lcic;

    .line 2
    .line 3
    iget-object v1, p0, Lchg;->d:Lcld;

    .line 4
    .line 5
    if-eqz v1, :cond_1

    .line 6
    .line 7
    iget-object p0, p0, Lchg;->a:Lchi;

    .line 8
    .line 9
    iget-object p0, p0, Lchi;->f:Lcic;

    .line 10
    .line 11
    if-ne p0, v0, :cond_0

    .line 12
    .line 13
    const/4 p0, 0x1

    .line 14
    goto :goto_0

    .line 15
    :cond_0
    const/4 p0, 0x0

    .line 16
    :goto_0
    invoke-interface {v1, p0}, Lcld;->d(Z)V

    .line 17
    .line 18
    .line 19
    :cond_1
    return-void
.end method


# virtual methods
.method public final a(Lclq;)V
    .locals 2

    .line 1
    const-string v0, "CREATE TABLE IF NOT EXISTS room_master_table (id INTEGER PRIMARY KEY,identity_hash TEXT)"

    .line 2
    .line 3
    invoke-virtual {p1, v0}, Lclq;->a(Ljava/lang/String;)Lckx;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    :try_start_0
    invoke-interface {v0}, Lckx;->m()Z
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_3

    .line 8
    .line 9
    .line 10
    invoke-interface {v0}, Ljava/lang/AutoCloseable;->close()V

    .line 11
    .line 12
    .line 13
    iget-object p0, p0, Lchg;->b:Lcij;

    .line 14
    .line 15
    new-instance v0, Ljava/lang/StringBuilder;

    .line 16
    .line 17
    const-string v1, "INSERT OR REPLACE INTO room_master_table (id,identity_hash) VALUES(42, \'"

    .line 18
    .line 19
    invoke-direct {v0, v1}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    .line 20
    .line 21
    .line 22
    iget-object p0, p0, Lcij;->b:Ljava/lang/String;

    .line 23
    .line 24
    invoke-virtual {v0, p0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 25
    .line 26
    .line 27
    const-string p0, "\')"

    .line 28
    .line 29
    invoke-virtual {v0, p0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 30
    .line 31
    .line 32
    invoke-virtual {v0}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 33
    .line 34
    .line 35
    move-result-object p0

    .line 36
    invoke-virtual {p1, p0}, Lclq;->a(Ljava/lang/String;)Lckx;

    .line 37
    .line 38
    .line 39
    move-result-object p0

    .line 40
    :try_start_1
    invoke-interface {p0}, Lckx;->m()Z
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 41
    .line 42
    .line 43
    invoke-interface {p0}, Ljava/lang/AutoCloseable;->close()V

    .line 44
    .line 45
    .line 46
    return-void

    .line 47
    :catchall_0
    move-exception p1

    .line 48
    :try_start_2
    throw p1
    :try_end_2
    .catchall {:try_start_2 .. :try_end_2} :catchall_1

    .line 49
    :catchall_1
    move-exception v0

    .line 50
    :try_start_3
    invoke-interface {p0}, Ljava/lang/AutoCloseable;->close()V
    :try_end_3
    .catchall {:try_start_3 .. :try_end_3} :catchall_2

    .line 51
    .line 52
    .line 53
    goto :goto_0

    .line 54
    :catchall_2
    move-exception p0

    .line 55
    invoke-static {p1, p0}, Lzyn;->d(Ljava/lang/Throwable;Ljava/lang/Throwable;)V

    .line 56
    .line 57
    .line 58
    :goto_0
    throw v0

    .line 59
    :catchall_3
    move-exception p0

    .line 60
    :try_start_4
    throw p0
    :try_end_4
    .catchall {:try_start_4 .. :try_end_4} :catchall_4

    .line 61
    :catchall_4
    move-exception p1

    .line 62
    :try_start_5
    invoke-interface {v0}, Ljava/lang/AutoCloseable;->close()V
    :try_end_5
    .catchall {:try_start_5 .. :try_end_5} :catchall_5

    .line 63
    .line 64
    .line 65
    goto :goto_1

    .line 66
    :catchall_5
    move-exception v0

    .line 67
    invoke-static {p0, v0}, Lzyn;->d(Ljava/lang/Throwable;Ljava/lang/Throwable;)V

    .line 68
    .line 69
    .line 70
    :goto_1
    throw p1
.end method
