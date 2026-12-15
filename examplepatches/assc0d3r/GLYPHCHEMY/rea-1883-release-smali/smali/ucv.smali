.class public final Lucv;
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

.field public final h:Ljava/lang/Object;

.field public final i:Ljava/lang/Object;


# direct methods
.method public constructor <init>(Labug;Labug;Labug;Labug;Labug;Labug;Labug;Labug;Labug;)V
    .locals 0

    .line 35
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iput-object p1, p0, Lucv;->h:Ljava/lang/Object;

    iput-object p2, p0, Lucv;->f:Ljava/lang/Object;

    iput-object p3, p0, Lucv;->i:Ljava/lang/Object;

    iput-object p4, p0, Lucv;->e:Ljava/lang/Object;

    iput-object p5, p0, Lucv;->b:Ljava/lang/Object;

    iput-object p6, p0, Lucv;->a:Ljava/lang/Object;

    iput-object p7, p0, Lucv;->c:Ljava/lang/Object;

    iput-object p8, p0, Lucv;->g:Ljava/lang/Object;

    iput-object p9, p0, Lucv;->d:Ljava/lang/Object;

    return-void
.end method

.method public constructor <init>(Labug;Labug;Labug;Labug;Labug;Labug;Labug;Labug;Labug;[B)V
    .locals 0

    .line 33
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iput-object p1, p0, Lucv;->e:Ljava/lang/Object;

    iput-object p2, p0, Lucv;->c:Ljava/lang/Object;

    iput-object p3, p0, Lucv;->b:Ljava/lang/Object;

    iput-object p4, p0, Lucv;->a:Ljava/lang/Object;

    iput-object p5, p0, Lucv;->f:Ljava/lang/Object;

    iput-object p6, p0, Lucv;->h:Ljava/lang/Object;

    iput-object p7, p0, Lucv;->g:Ljava/lang/Object;

    iput-object p8, p0, Lucv;->i:Ljava/lang/Object;

    iput-object p9, p0, Lucv;->d:Ljava/lang/Object;

    return-void
.end method

.method public constructor <init>(Landroid/content/Context;Luau;Lubv;Lubx;Lucg;Lysr;Lwrk;Ljava/util/concurrent/Executor;Ltxg;)V
    .locals 0

    .line 34
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iput-object p1, p0, Lucv;->g:Ljava/lang/Object;

    iput-object p2, p0, Lucv;->c:Ljava/lang/Object;

    iput-object p3, p0, Lucv;->b:Ljava/lang/Object;

    iput-object p4, p0, Lucv;->d:Ljava/lang/Object;

    iput-object p5, p0, Lucv;->e:Ljava/lang/Object;

    iput-object p6, p0, Lucv;->a:Ljava/lang/Object;

    iput-object p7, p0, Lucv;->f:Ljava/lang/Object;

    iput-object p8, p0, Lucv;->h:Ljava/lang/Object;

    iput-object p9, p0, Lucv;->i:Ljava/lang/Object;

    return-void
.end method

.method public constructor <init>(Landroid/content/Context;Lwsj;Lysr;Ludr;Lwrk;Lucz;Ljava/util/concurrent/Executor;Ltxg;)V
    .locals 1

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    new-instance v0, Ljava/util/HashMap;

    .line 5
    .line 6
    invoke-direct {v0}, Ljava/util/HashMap;-><init>()V

    .line 7
    .line 8
    .line 9
    iput-object v0, p0, Lucv;->f:Ljava/lang/Object;

    .line 10
    .line 11
    iput-object p1, p0, Lucv;->g:Ljava/lang/Object;

    .line 12
    .line 13
    iput-object p2, p0, Lucv;->a:Ljava/lang/Object;

    .line 14
    .line 15
    iput-object p3, p0, Lucv;->b:Ljava/lang/Object;

    .line 16
    .line 17
    iput-object p4, p0, Lucv;->c:Ljava/lang/Object;

    .line 18
    .line 19
    iput-object p5, p0, Lucv;->d:Ljava/lang/Object;

    .line 20
    .line 21
    iput-object p6, p0, Lucv;->e:Ljava/lang/Object;

    .line 22
    .line 23
    iput-object p7, p0, Lucv;->h:Ljava/lang/Object;

    .line 24
    .line 25
    iput-object p8, p0, Lucv;->i:Ljava/lang/Object;

    .line 26
    .line 27
    new-instance p0, Lysr;

    .line 28
    .line 29
    invoke-direct {p0, p7}, Lysr;-><init>(Ljava/util/concurrent/Executor;)V

    .line 30
    .line 31
    .line 32
    return-void
.end method


# virtual methods
.method public final a(Ljava/lang/String;Ltxx;IJLjava/lang/String;Landroid/net/Uri;Ljava/lang/String;JLtxs;Lucu;ILjava/util/List;Laavs;)Lycb;
    .locals 16

    move-object/from16 v15, p12

    .line 1
    new-instance v0, Luct;

    move-object/from16 v1, p0

    move-object/from16 v2, p2

    move/from16 v3, p3

    move-wide/from16 v4, p4

    move-object/from16 v6, p6

    move-object/from16 v7, p7

    move-object/from16 v8, p8

    move-wide/from16 v9, p9

    move-object/from16 v11, p11

    move/from16 v12, p13

    move-object/from16 v13, p14

    move-object/from16 v14, p15

    invoke-direct/range {v0 .. v14}, Luct;-><init>(Lucv;Ltxx;IJLjava/lang/String;Landroid/net/Uri;Ljava/lang/String;JLtxs;ILjava/util/List;Laavs;)V

    new-instance v2, Lrhf;

    const/16 v3, 0x8

    invoke-direct {v2, v3}, Lrhf;-><init>(I)V

    new-instance v3, Lycc;

    invoke-direct {v3, v2}, Lycc;-><init>(Ljava/util/concurrent/Callable;)V

    .line 2
    invoke-static {v3}, Luds;->d(Lycb;)Luds;

    move-result-object v2

    iget-object v4, v1, Lucv;->h:Ljava/lang/Object;

    .line 3
    invoke-virtual {v2, v0, v4}, Luds;->g(Lyah;Ljava/util/concurrent/Executor;)Luds;

    move-result-object v0

    new-instance v2, Lubf;

    const/4 v5, 0x4

    const/4 v6, 0x0

    invoke-direct {v2, v15, v7, v5, v6}, Lubf;-><init>(Ljava/lang/Object;Ljava/lang/Object;I[B)V

    .line 4
    invoke-virtual {v0, v2, v4}, Luds;->g(Lyah;Ljava/util/concurrent/Executor;)Luds;

    move-result-object v0

    new-instance v2, Lubf;

    const/4 v5, 0x5

    invoke-direct {v2, v1, v15, v5, v6}, Lubf;-><init>(Ljava/lang/Object;Ljava/lang/Object;I[B)V

    const-class v5, Ljava/lang/Exception;

    .line 5
    invoke-virtual {v0, v5, v2, v4}, Luds;->c(Ljava/lang/Class;Lyah;Ljava/util/concurrent/Executor;)Luds;

    move-result-object v0

    iget-object v2, v1, Lucv;->i:Ljava/lang/Object;

    .line 6
    invoke-interface {v2}, Ltxg;->w()V

    new-instance v2, Lgkv;

    const/4 v5, 0x7

    move-object/from16 p4, v0

    move-object/from16 p2, v1

    move-object/from16 p1, v2

    move/from16 p5, v5

    move-object/from16 p6, v6

    move-object/from16 p3, v7

    invoke-direct/range {p1 .. p6}, Lgkv;-><init>(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;I[C)V

    move-object/from16 v1, p1

    .line 7
    sget v2, Lwnx;->a:I

    .line 8
    invoke-static {}, Lwmz;->b()Lwnp;

    move-result-object v2

    new-instance v5, Lyai;

    const/4 v6, 0x1

    invoke-direct {v5, v2, v1, v6}, Lyai;-><init>(Ljava/lang/Object;Ljava/lang/Object;I)V

    .line 9
    new-instance v1, Lycw;

    .line 10
    invoke-direct {v1, v5}, Lycw;-><init>(Ljava/util/concurrent/Callable;)V

    .line 11
    invoke-interface {v4, v1}, Ljava/util/concurrent/Executor;->execute(Ljava/lang/Runnable;)V

    .line 12
    invoke-static {v1}, Luds;->d(Lycb;)Luds;

    move-result-object v1

    new-instance v2, Ltyf;

    const/4 v5, 0x6

    move-object/from16 p2, p0

    move-object/from16 p5, p7

    move-object/from16 p3, v0

    move-object/from16 p1, v2

    move-object/from16 p4, v3

    move/from16 p6, v5

    invoke-direct/range {p1 .. p6}, Ltyf;-><init>(Lucv;Luds;Lycc;Landroid/net/Uri;I)V

    move-object/from16 v0, p1

    .line 13
    invoke-virtual {v1, v0, v4}, Luds;->g(Lyah;Ljava/util/concurrent/Executor;)Luds;

    move-result-object v0

    return-object v0
.end method

.method public final b(Landroid/net/Uri;)Lycb;
    .locals 1

    .line 1
    iget-object v0, p0, Lucv;->i:Ljava/lang/Object;

    .line 2
    .line 3
    invoke-interface {v0}, Ltxg;->w()V

    .line 4
    .line 5
    .line 6
    iget-object p0, p0, Lucv;->f:Ljava/lang/Object;

    .line 7
    .line 8
    check-cast p0, Ljava/util/HashMap;

    .line 9
    .line 10
    invoke-virtual {p0, p1}, Ljava/util/HashMap;->remove(Ljava/lang/Object;)Ljava/lang/Object;

    .line 11
    .line 12
    .line 13
    move-result-object p0

    .line 14
    check-cast p0, Lycb;

    .line 15
    .line 16
    if-nez p0, :cond_0

    .line 17
    .line 18
    sget-object p0, Lybx;->a:Lycb;

    .line 19
    .line 20
    :cond_0
    return-object p0
.end method

.method public final c(Landroid/net/Uri;)Lycb;
    .locals 1

    .line 1
    iget-object v0, p0, Lucv;->i:Ljava/lang/Object;

    .line 2
    .line 3
    invoke-interface {v0}, Ltxg;->w()V

    .line 4
    .line 5
    .line 6
    iget-object p0, p0, Lucv;->f:Ljava/lang/Object;

    .line 7
    .line 8
    check-cast p0, Ljava/util/HashMap;

    .line 9
    .line 10
    invoke-virtual {p0, p1}, Ljava/util/HashMap;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 11
    .line 12
    .line 13
    move-result-object p0

    .line 14
    check-cast p0, Lycb;

    .line 15
    .line 16
    invoke-static {p0}, Lwrk;->h(Ljava/lang/Object;)Lwrk;

    .line 17
    .line 18
    .line 19
    move-result-object p0

    .line 20
    new-instance p1, Lybx;

    .line 21
    .line 22
    invoke-direct {p1, p0}, Lybx;-><init>(Ljava/lang/Object;)V

    .line 23
    .line 24
    .line 25
    return-object p1
.end method

.method public final d(Landroid/net/Uri;)V
    .locals 4

    .line 1
    invoke-virtual {p0, p1}, Lucv;->c(Landroid/net/Uri;)Lycb;

    .line 2
    .line 3
    .line 4
    move-result-object v0

    .line 5
    new-instance v1, Luba;

    .line 6
    .line 7
    const/16 v2, 0x11

    .line 8
    .line 9
    const/4 v3, 0x0

    .line 10
    invoke-direct {v1, p0, p1, v2, v3}, Luba;-><init>(Ljava/lang/Object;Ljava/lang/Object;I[B)V

    .line 11
    .line 12
    .line 13
    sget p1, Lwnx;->a:I

    .line 14
    .line 15
    invoke-static {}, Lwmz;->b()Lwnp;

    .line 16
    .line 17
    .line 18
    move-result-object p1

    .line 19
    new-instance v2, Lyaj;

    .line 20
    .line 21
    const/4 v3, 0x1

    .line 22
    invoke-direct {v2, p1, v1, v3}, Lyaj;-><init>(Lwnp;Lyah;I)V

    .line 23
    .line 24
    .line 25
    sget p1, Lyab;->c:I

    .line 26
    .line 27
    iget-object p0, p0, Lucv;->h:Ljava/lang/Object;

    .line 28
    .line 29
    new-instance p1, Lxzz;

    .line 30
    .line 31
    invoke-direct {p1, v0, v2}, Lxzz;-><init>(Lycb;Lyah;)V

    .line 32
    .line 33
    .line 34
    invoke-static {p0, p1}, Lxku;->ab(Ljava/util/concurrent/Executor;Lxzq;)Ljava/util/concurrent/Executor;

    .line 35
    .line 36
    .line 37
    move-result-object p0

    .line 38
    invoke-interface {v0, p1, p0}, Lycb;->b(Ljava/lang/Runnable;Ljava/util/concurrent/Executor;)V

    .line 39
    .line 40
    .line 41
    return-void
.end method

.method public final e(Landroid/net/Uri;Ljava/util/List;)I
    .locals 10

    .line 1
    const-string v0, "%s: Failed to delete unaccounted file!"

    .line 2
    .line 3
    const-string v1, "ExpirationHandler"

    .line 4
    .line 5
    const/4 v2, 0x1

    .line 6
    const/4 v3, 0x0

    .line 7
    :try_start_0
    iget-object v4, p0, Lucv;->a:Ljava/lang/Object;

    .line 8
    .line 9
    move-object v5, v4

    .line 10
    check-cast v5, Lysr;

    .line 11
    .line 12
    invoke-virtual {v5, p1}, Lysr;->n(Landroid/net/Uri;)Z

    .line 13
    .line 14
    .line 15
    move-result v5

    .line 16
    if-eqz v5, :cond_4

    .line 17
    .line 18
    move-object v5, v4

    .line 19
    check-cast v5, Lysr;

    .line 20
    .line 21
    invoke-virtual {v5, p1}, Lysr;->h(Landroid/net/Uri;)Ljava/lang/Iterable;

    .line 22
    .line 23
    .line 24
    move-result-object p1

    .line 25
    invoke-interface {p1}, Ljava/lang/Iterable;->iterator()Ljava/util/Iterator;

    .line 26
    .line 27
    .line 28
    move-result-object p1
    :try_end_0
    .catch Ljava/io/IOException; {:try_start_0 .. :try_end_0} :catch_2

    .line 29
    move v5, v3

    .line 30
    :goto_0
    :try_start_1
    invoke-interface {p1}, Ljava/util/Iterator;->hasNext()Z

    .line 31
    .line 32
    .line 33
    move-result v6

    .line 34
    if-eqz v6, :cond_3

    .line 35
    .line 36
    invoke-interface {p1}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 37
    .line 38
    .line 39
    move-result-object v6

    .line 40
    check-cast v6, Landroid/net/Uri;
    :try_end_1
    .catch Ljava/io/IOException; {:try_start_1 .. :try_end_1} :catch_1

    .line 41
    .line 42
    :try_start_2
    invoke-interface {p2}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 43
    .line 44
    .line 45
    move-result-object v7

    .line 46
    :goto_1
    invoke-interface {v7}, Ljava/util/Iterator;->hasNext()Z

    .line 47
    .line 48
    .line 49
    move-result v8

    .line 50
    if-eqz v8, :cond_0

    .line 51
    .line 52
    invoke-interface {v7}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 53
    .line 54
    .line 55
    move-result-object v8

    .line 56
    check-cast v8, Landroid/net/Uri;

    .line 57
    .line 58
    invoke-virtual {v6}, Landroid/net/Uri;->toString()Ljava/lang/String;

    .line 59
    .line 60
    .line 61
    move-result-object v9

    .line 62
    invoke-virtual {v8}, Landroid/net/Uri;->toString()Ljava/lang/String;

    .line 63
    .line 64
    .line 65
    move-result-object v8

    .line 66
    invoke-virtual {v9, v8}, Ljava/lang/String;->startsWith(Ljava/lang/String;)Z

    .line 67
    .line 68
    .line 69
    move-result v8

    .line 70
    if-nez v8, :cond_2

    .line 71
    .line 72
    goto :goto_1

    .line 73
    :cond_0
    move-object v7, v4

    .line 74
    check-cast v7, Lysr;

    .line 75
    .line 76
    invoke-virtual {v7, v6}, Lysr;->o(Landroid/net/Uri;)Z

    .line 77
    .line 78
    .line 79
    move-result v7

    .line 80
    if-eqz v7, :cond_1

    .line 81
    .line 82
    invoke-virtual {p0, v6, p2}, Lucv;->e(Landroid/net/Uri;Ljava/util/List;)I

    .line 83
    .line 84
    .line 85
    move-result v6

    .line 86
    add-int/2addr v5, v6

    .line 87
    goto :goto_2

    .line 88
    :cond_1
    invoke-virtual {v6}, Landroid/net/Uri;->getPath()Ljava/lang/String;

    .line 89
    .line 90
    .line 91
    sget v7, Lucy;->a:I

    .line 92
    .line 93
    move-object v7, v4

    .line 94
    check-cast v7, Lysr;

    .line 95
    .line 96
    invoke-virtual {v7, v6}, Lysr;->l(Landroid/net/Uri;)V
    :try_end_2
    .catch Ljava/io/IOException; {:try_start_2 .. :try_end_2} :catch_0

    .line 97
    .line 98
    .line 99
    add-int/lit8 v5, v5, 0x1

    .line 100
    .line 101
    goto :goto_2

    .line 102
    :catch_0
    move-exception v6

    .line 103
    :try_start_3
    new-array v7, v2, [Ljava/lang/Object;

    .line 104
    .line 105
    aput-object v1, v7, v3

    .line 106
    .line 107
    invoke-static {v6, v0, v7}, Lucy;->f(Ljava/lang/Throwable;Ljava/lang/String;[Ljava/lang/Object;)V
    :try_end_3
    .catch Ljava/io/IOException; {:try_start_3 .. :try_end_3} :catch_1

    .line 108
    .line 109
    .line 110
    :cond_2
    :goto_2
    goto :goto_0

    .line 111
    :catch_1
    move-exception p0

    .line 112
    goto :goto_3

    .line 113
    :catch_2
    move-exception p0

    .line 114
    move v5, v3

    .line 115
    :goto_3
    new-array p1, v2, [Ljava/lang/Object;

    .line 116
    .line 117
    aput-object v1, p1, v3

    .line 118
    .line 119
    invoke-static {p0, v0, p1}, Lucy;->f(Ljava/lang/Throwable;Ljava/lang/String;[Ljava/lang/Object;)V

    .line 120
    .line 121
    .line 122
    :cond_3
    move v3, v5

    .line 123
    :cond_4
    return v3
.end method

.method public final f()Lycb;
    .locals 4

    .line 1
    iget-object v0, p0, Lucv;->c:Ljava/lang/Object;

    .line 2
    .line 3
    invoke-interface {v0}, Luau;->e()Lycb;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    new-instance v1, Ltgh;

    .line 8
    .line 9
    const/16 v2, 0xa

    .line 10
    .line 11
    invoke-direct {v1, p0, v2}, Ltgh;-><init>(Ljava/lang/Object;I)V

    .line 12
    .line 13
    .line 14
    iget-object v2, p0, Lucv;->h:Ljava/lang/Object;

    .line 15
    .line 16
    invoke-static {v0, v1, v2}, Lwcs;->I(Lycb;Lyah;Ljava/util/concurrent/Executor;)Lycb;

    .line 17
    .line 18
    .line 19
    move-result-object v0

    .line 20
    new-instance v1, Ltgh;

    .line 21
    .line 22
    const/16 v3, 0x8

    .line 23
    .line 24
    invoke-direct {v1, p0, v3}, Ltgh;-><init>(Ljava/lang/Object;I)V

    .line 25
    .line 26
    .line 27
    invoke-static {v0, v1, v2}, Lwcs;->I(Lycb;Lyah;Ljava/util/concurrent/Executor;)Lycb;

    .line 28
    .line 29
    .line 30
    move-result-object p0

    .line 31
    return-object p0
.end method
