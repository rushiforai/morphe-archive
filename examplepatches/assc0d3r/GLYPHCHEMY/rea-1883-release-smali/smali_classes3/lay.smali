.class public final synthetic Llay;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lyah;


# instance fields
.field private final synthetic $cid:I

.field public final synthetic a:Ljava/lang/Object;

.field public final synthetic b:Ljava/lang/Object;

.field public final synthetic c:Ljava/lang/Object;


# direct methods
.method public synthetic constructor <init>(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;I)V
    .locals 0

    .line 1
    iput p4, p0, Llay;->$cid:I

    .line 2
    .line 3
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    iput-object p1, p0, Llay;->a:Ljava/lang/Object;

    .line 7
    .line 8
    iput-object p2, p0, Llay;->b:Ljava/lang/Object;

    .line 9
    .line 10
    iput-object p3, p0, Llay;->c:Ljava/lang/Object;

    .line 11
    .line 12
    return-void
.end method

.method public synthetic constructor <init>(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;I[B)V
    .locals 0

    .line 13
    iput p4, p0, Llay;->$cid:I

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iput-object p1, p0, Llay;->a:Ljava/lang/Object;

    iput-object p2, p0, Llay;->c:Ljava/lang/Object;

    iput-object p3, p0, Llay;->b:Ljava/lang/Object;

    return-void
.end method

.method public synthetic constructor <init>(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;I[C)V
    .locals 0

    .line 14
    iput p4, p0, Llay;->$cid:I

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iput-object p1, p0, Llay;->b:Ljava/lang/Object;

    iput-object p2, p0, Llay;->c:Ljava/lang/Object;

    iput-object p3, p0, Llay;->a:Ljava/lang/Object;

    return-void
.end method

.method public synthetic constructor <init>(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;I[I)V
    .locals 0

    .line 15
    iput p4, p0, Llay;->$cid:I

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iput-object p1, p0, Llay;->c:Ljava/lang/Object;

    iput-object p2, p0, Llay;->b:Ljava/lang/Object;

    iput-object p3, p0, Llay;->a:Ljava/lang/Object;

    return-void
.end method

.method public synthetic constructor <init>(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;I[S)V
    .locals 0

    .line 16
    iput p4, p0, Llay;->$cid:I

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iput-object p1, p0, Llay;->b:Ljava/lang/Object;

    iput-object p2, p0, Llay;->a:Ljava/lang/Object;

    iput-object p3, p0, Llay;->c:Ljava/lang/Object;

    return-void
.end method

.method public synthetic constructor <init>(Lubv;Laaxe;Laaxe;I)V
    .locals 0

    .line 17
    iput p4, p0, Llay;->$cid:I

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iput-object p1, p0, Llay;->c:Ljava/lang/Object;

    iput-object p2, p0, Llay;->a:Ljava/lang/Object;

    iput-object p3, p0, Llay;->b:Ljava/lang/Object;

    return-void
.end method


# virtual methods
.method public final a(Ljava/lang/Object;)Lycb;
    .locals 22

    move-object/from16 v0, p0

    .line 1
    iget v1, v0, Llay;->$cid:I

    const/4 v2, 0x0

    const/4 v3, 0x7

    const/4 v4, 0x3

    const-wide/16 v5, 0x0

    const/16 v7, 0xf

    const/4 v8, 0x6

    const/4 v9, 0x2

    const/16 v10, 0x8

    const/4 v11, 0x0

    const/4 v12, 0x1

    packed-switch v1, :pswitch_data_0

    move-object/from16 v1, p1

    check-cast v1, Ljava/lang/Boolean;

    .line 2
    invoke-virtual {v1}, Ljava/lang/Boolean;->booleanValue()Z

    move-result v1

    if-eqz v1, :cond_13

    .line 3
    iget-object v1, v0, Llay;->a:Ljava/lang/Object;

    iget-object v2, v0, Llay;->b:Ljava/lang/Object;

    iget-object v0, v0, Llay;->c:Ljava/lang/Object;

    move-object v4, v2

    check-cast v4, Laaxe;

    .line 4
    invoke-virtual {v4}, Laaxe;->q()Laawz;

    move-result-object v4

    .line 5
    invoke-virtual {v4}, Laawz;->O()V

    iget-object v5, v4, Laawz;->b:Laaxe;

    .line 6
    check-cast v5, Ltxx;

    iget v6, v5, Ltxx;->b:I

    or-int/2addr v6, v10

    iput v6, v5, Ltxx;->b:I

    iput-boolean v11, v5, Ltxx;->f:Z

    .line 7
    invoke-virtual {v4}, Laawz;->J()Laaxe;

    move-result-object v4

    check-cast v4, Ltxx;

    move-object v5, v0

    check-cast v5, Lubv;

    iget-object v6, v5, Lubv;->j:Ljava/lang/Object;

    .line 8
    invoke-interface {v6, v4}, Luau;->g(Ltxx;)Lycb;

    move-result-object v6

    .line 9
    invoke-static {v6}, Luds;->d(Lycb;)Luds;

    move-result-object v7

    new-instance v9, Lqbl;

    move-object v11, v1

    check-cast v11, Laaxe;

    invoke-direct {v9, v5, v4, v11, v10}, Lqbl;-><init>(Lubv;Laaxe;Laaxe;I)V

    iget-object v4, v5, Lubv;->e:Ljava/lang/Object;

    .line 10
    invoke-virtual {v7, v9, v4}, Luds;->g(Lyah;Ljava/util/concurrent/Executor;)Luds;

    move-result-object v7

    new-instance v9, Ltir;

    const/4 v10, 0x5

    invoke-direct {v9, v10}, Ltir;-><init>(I)V

    .line 11
    invoke-virtual {v7, v9, v4}, Luds;->g(Lyah;Ljava/util/concurrent/Executor;)Luds;

    move-result-object v7

    new-instance v9, Lsnv;

    invoke-direct {v9, v1, v3}, Lsnv;-><init>(Ljava/lang/Object;I)V

    .line 12
    invoke-virtual {v7, v9, v4}, Luds;->g(Lyah;Ljava/util/concurrent/Executor;)Luds;

    move-result-object v3

    new-instance v7, Ltgh;

    const/16 v9, 0x10

    invoke-direct {v7, v6, v9}, Ltgh;-><init>(Ljava/lang/Object;I)V

    .line 13
    invoke-virtual {v3, v7, v4}, Luds;->g(Lyah;Ljava/util/concurrent/Executor;)Luds;

    move-result-object v3

    new-instance v4, Lqbl;

    check-cast v2, Ltxx;

    invoke-direct {v4, v0, v1, v2, v8}, Lqbl;-><init>(Ljava/lang/Object;Ljava/lang/Object;Ltxx;I)V

    .line 14
    invoke-virtual {v5, v3, v4}, Lubv;->z(Lycb;Lyah;)Lycb;

    move-result-object v0

    return-object v0

    .line 15
    :pswitch_0
    move-object/from16 v1, p1

    check-cast v1, Ljava/util/List;

    .line 16
    invoke-interface {v1}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    move-result-object v1

    :goto_0
    iget-object v3, v0, Llay;->c:Ljava/lang/Object;

    iget-object v4, v0, Llay;->a:Ljava/lang/Object;

    invoke-interface {v1}, Ljava/util/Iterator;->hasNext()Z

    move-result v5

    if-eqz v5, :cond_0

    iget-object v5, v0, Llay;->b:Ljava/lang/Object;

    invoke-interface {v1}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    move-result-object v6

    check-cast v6, Ltxx;

    check-cast v4, Lubv;

    iget-object v7, v4, Lubv;->j:Ljava/lang/Object;

    .line 17
    invoke-interface {v7, v6}, Luau;->g(Ltxx;)Lycb;

    move-result-object v7

    new-instance v8, Ltcc;

    const/16 v9, 0x14

    invoke-direct {v8, v5, v6, v9, v2}, Ltcc;-><init>(Ljava/lang/Object;Ljava/lang/Object;I[B)V

    .line 18
    invoke-virtual {v4, v7, v8}, Lubv;->z(Lycb;Lyah;)Lycb;

    move-result-object v4

    .line 19
    invoke-interface {v3, v4}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    goto :goto_0

    .line 20
    :cond_0
    invoke-static {v3}, Lvki;->J(Ljava/lang/Iterable;)Lucg;

    move-result-object v0

    new-instance v1, Lrhf;

    const/4 v2, 0x4

    invoke-direct {v1, v2}, Lrhf;-><init>(I)V

    check-cast v4, Lubv;

    iget-object v2, v4, Lubv;->e:Ljava/lang/Object;

    .line 21
    invoke-virtual {v0, v1, v2}, Lucg;->x(Ljava/util/concurrent/Callable;Ljava/util/concurrent/Executor;)Lycb;

    move-result-object v0

    return-object v0

    .line 22
    :pswitch_1
    move-object/from16 v1, p1

    check-cast v1, Ltxq;

    iget-object v2, v0, Llay;->a:Ljava/lang/Object;

    if-eqz v1, :cond_1

    check-cast v2, Ltxq;

    .line 23
    invoke-static {v2, v1}, Lubv;->k(Ltxq;Ltxq;)Lwrk;

    move-result-object v0

    .line 24
    new-instance v1, Lybx;

    invoke-direct {v1, v0}, Lybx;-><init>(Ljava/lang/Object;)V

    goto/16 :goto_4

    :cond_1
    iget-object v1, v0, Llay;->b:Ljava/lang/Object;

    iget-object v0, v0, Llay;->c:Ljava/lang/Object;

    check-cast v1, Laaxe;

    .line 25
    invoke-virtual {v1}, Laaxe;->q()Laawz;

    move-result-object v1

    .line 26
    invoke-virtual {v1}, Laawz;->O()V

    iget-object v3, v1, Laawz;->b:Laaxe;

    .line 27
    check-cast v3, Ltxx;

    iget v4, v3, Ltxx;->b:I

    or-int/2addr v4, v10

    iput v4, v3, Ltxx;->b:I

    iput-boolean v12, v3, Ltxx;->f:Z

    .line 28
    invoke-virtual {v1}, Laawz;->J()Laaxe;

    move-result-object v1

    check-cast v1, Ltxx;

    check-cast v0, Lubv;

    iget-object v3, v0, Lubv;->j:Ljava/lang/Object;

    .line 29
    invoke-interface {v3, v1}, Luau;->g(Ltxx;)Lycb;

    move-result-object v1

    new-instance v3, Ltgh;

    invoke-direct {v3, v2, v7}, Ltgh;-><init>(Ljava/lang/Object;I)V

    .line 30
    invoke-virtual {v0, v1, v3}, Lubv;->z(Lycb;Lyah;)Lycb;

    move-result-object v0

    return-object v0

    .line 31
    :pswitch_2
    move-object/from16 v1, p1

    check-cast v1, Ludf;

    iget-object v2, v0, Llay;->a:Ljava/lang/Object;

    check-cast v2, Ltxn;

    iget-object v3, v2, Ltxn;->c:Ljava/lang/String;

    iget-object v0, v0, Llay;->b:Ljava/lang/Object;

    check-cast v0, Ltxq;

    iget-object v3, v0, Ltxq;->d:Ljava/lang/String;

    .line 32
    sget v3, Lucy;->a:I

    iget v1, v1, Ludf;->a:I

    .line 33
    invoke-static {v0, v2, v1}, Lubv;->J(Ltxq;Ltxn;I)V

    .line 34
    sget-object v0, Lybx;->a:Lycb;

    return-object v0

    .line 35
    :pswitch_3
    move-object/from16 v1, p1

    check-cast v1, Ltyb;

    iget-object v2, v0, Llay;->b:Ljava/lang/Object;

    iget-object v3, v0, Llay;->a:Ljava/lang/Object;

    iget-object v0, v0, Llay;->c:Ljava/lang/Object;

    check-cast v0, Lubv;

    check-cast v3, Ltxn;

    check-cast v2, Ltxq;

    .line 36
    invoke-virtual {v0, v1, v3, v2}, Lubv;->p(Ltyb;Ltxn;Ltxq;)Lycb;

    move-result-object v0

    return-object v0

    :pswitch_4
    iget-object v1, v0, Llay;->c:Ljava/lang/Object;

    .line 37
    move-object/from16 v2, p1

    check-cast v2, Ljava/lang/Exception;

    check-cast v1, Ljava/util/concurrent/atomic/AtomicReference;

    .line 38
    invoke-virtual {v1}, Ljava/util/concurrent/atomic/AtomicReference;->get()Ljava/lang/Object;

    move-result-object v1

    check-cast v1, Ltxq;

    if-nez v1, :cond_2

    .line 39
    sget-object v1, Ltxq;->a:Ltxq;

    :cond_2
    move-object v7, v1

    iget-object v1, v0, Llay;->a:Ljava/lang/Object;

    iget-object v0, v0, Llay;->b:Ljava/lang/Object;

    instance-of v3, v2, Ltxe;

    .line 40
    sget-object v9, Lybx;->a:Lycb;

    if-eqz v3, :cond_3

    .line 41
    move-object v6, v2

    check-cast v6, Ltxe;

    iget-object v3, v6, Ltxe;->a:Ltxd;

    .line 42
    sget v3, Lucy;->a:I

    new-instance v3, Ltyf;

    move-object v4, v0

    check-cast v4, Lubv;

    move-object v5, v1

    check-cast v5, Ltxx;

    const/4 v8, 0x2

    invoke-direct/range {v3 .. v8}, Ltyf;-><init>(Lubv;Ltxx;Ltxe;Ltxq;I)V

    .line 43
    invoke-virtual {v4, v9, v3}, Lubv;->z(Lycb;Lyah;)Lycb;

    move-result-object v9

    goto :goto_3

    .line 44
    :cond_3
    instance-of v3, v2, Ltwo;

    if-eqz v3, :cond_5

    .line 45
    sget v3, Lucy;->a:I

    .line 46
    move-object v3, v2

    check-cast v3, Ltwo;

    iget-object v10, v3, Ltwo;->a:Lwyx;

    move-object v3, v10

    check-cast v3, Lxed;

    iget v12, v3, Lxed;->d:I

    :goto_1
    if-ge v11, v12, :cond_5

    .line 47
    invoke-interface {v10, v11}, Ljava/util/List;->get(I)Ljava/lang/Object;

    move-result-object v3

    .line 48
    check-cast v3, Ljava/lang/Throwable;

    instance-of v4, v3, Ltxe;

    if-nez v4, :cond_4

    const-string v3, "%s: Expecting DownloadException\'s in AggregateException"

    const-string v4, "FileGroupManager"

    .line 49
    invoke-static {v3, v4}, Lucy;->b(Ljava/lang/String;Ljava/lang/Object;)V

    move-object v4, v0

    goto :goto_2

    .line 50
    :cond_4
    move-object v6, v3

    check-cast v6, Ltxe;

    new-instance v3, Lgaa;

    move-object v5, v1

    check-cast v5, Laaxe;

    const/16 v8, 0xf

    move-object v4, v0

    invoke-direct/range {v3 .. v8}, Lgaa;-><init>(Ljava/lang/Object;Laaxe;Ljava/lang/Object;Ljava/lang/Object;I)V

    move-object v0, v4

    check-cast v0, Lubv;

    .line 51
    invoke-virtual {v0, v9, v3}, Lubv;->z(Lycb;Lyah;)Lycb;

    move-result-object v9

    :goto_2
    add-int/lit8 v11, v11, 0x1

    move-object v0, v4

    goto :goto_1

    :cond_5
    :goto_3
    move-object v4, v0

    .line 52
    new-instance v0, Ltgh;

    const/16 v1, 0x11

    invoke-direct {v0, v2, v1}, Ltgh;-><init>(Ljava/lang/Object;I)V

    move-object v1, v4

    check-cast v1, Lubv;

    .line 53
    invoke-virtual {v1, v9, v0}, Lubv;->z(Lycb;Lyah;)Lycb;

    move-result-object v0

    return-object v0

    .line 54
    :pswitch_5
    move-object/from16 v1, p1

    check-cast v1, Lubw;

    iget-object v1, v0, Llay;->a:Ljava/lang/Object;

    check-cast v1, Ltxq;

    .line 55
    invoke-static {v1}, Lubv;->I(Ltxq;)V

    iget-object v1, v0, Llay;->b:Ljava/lang/Object;

    check-cast v1, Lubv;

    iget-object v2, v1, Lubv;->l:Ljava/lang/Object;

    .line 56
    invoke-interface {v2}, Ltxg;->s()V

    iget-object v2, v1, Lubv;->j:Ljava/lang/Object;

    iget-object v0, v0, Llay;->c:Ljava/lang/Object;

    check-cast v0, Luce;

    iget-object v0, v0, Luce;->a:Ltxx;

    .line 57
    invoke-interface {v2, v0}, Luau;->i(Ltxx;)Lycb;

    move-result-object v0

    new-instance v2, Lsdc;

    invoke-direct {v2, v3}, Lsdc;-><init>(I)V

    .line 58
    invoke-virtual {v1, v0, v2}, Lubv;->z(Lycb;Lyah;)Lycb;

    move-result-object v0

    return-object v0

    .line 59
    :pswitch_6
    move-object/from16 v1, p1

    check-cast v1, Ljava/lang/Boolean;

    .line 60
    invoke-virtual {v1}, Ljava/lang/Boolean;->booleanValue()Z

    move-result v1

    if-nez v1, :cond_6

    iget-object v1, v0, Llay;->b:Ljava/lang/Object;

    iget-object v0, v0, Llay;->a:Ljava/lang/Object;

    check-cast v0, Ltxn;

    iget-object v2, v0, Ltxn;->c:Ljava/lang/String;

    check-cast v1, Ltxq;

    iget-object v3, v1, Ltxq;->d:Ljava/lang/String;

    new-array v4, v4, [Ljava/lang/Object;

    const-string v5, "FileGroupManager"

    aput-object v5, v4, v11

    aput-object v2, v4, v12

    aput-object v3, v4, v9

    const-string v2, "%s: Failed to set new state for file %s, filegroup %s"

    .line 61
    invoke-static {v2, v4}, Lucy;->d(Ljava/lang/String;[Ljava/lang/Object;)V

    const/16 v2, 0xe

    .line 62
    invoke-static {v1, v0, v2}, Lubv;->J(Ltxq;Ltxn;I)V

    .line 63
    :cond_6
    sget-object v0, Lybx;->a:Lycb;

    return-object v0

    .line 64
    :pswitch_7
    move-object/from16 v1, p1

    check-cast v1, Lwrk;

    iget-object v1, v0, Llay;->c:Ljava/lang/Object;

    check-cast v1, Lubv;

    iget-object v1, v1, Lubv;->j:Ljava/lang/Object;

    iget-object v2, v0, Llay;->a:Ljava/lang/Object;

    iget-object v0, v0, Llay;->b:Ljava/lang/Object;

    check-cast v0, Ltxx;

    check-cast v2, Ltxq;

    .line 65
    invoke-interface {v1, v0, v2}, Luau;->l(Ltxx;Ltxq;)Lycb;

    move-result-object v0

    return-object v0

    .line 66
    :pswitch_8
    move-object/from16 v1, p1

    check-cast v1, Ljava/lang/Void;

    iget-object v1, v0, Llay;->a:Ljava/lang/Object;

    move-object v2, v1

    check-cast v2, Ltxx;

    iget-object v1, v2, Ltxx;->c:Ljava/lang/String;

    iget-object v1, v2, Ltxx;->d:Ljava/lang/String;

    .line 67
    sget v1, Lucy;->a:I

    iget-object v1, v0, Llay;->b:Ljava/lang/Object;

    check-cast v1, Ltyt;

    iget-object v3, v1, Ltyt;->c:Lubk;

    .line 68
    invoke-virtual {v3}, Lubk;->e()Lycb;

    move-result-object v6

    new-instance v4, Lgaa;

    iget-object v1, v1, Ltyt;->g:Lyah;

    iget-object v0, v0, Llay;->c:Ljava/lang/Object;

    check-cast v0, Lwrk;

    const/16 v5, 0x13

    move-object/from16 v21, v3

    move-object v3, v0

    move-object v0, v4

    move-object v4, v1

    move-object/from16 v1, v21

    invoke-direct/range {v0 .. v5}, Lgaa;-><init>(Lubk;Ltxx;Lwrk;Lyah;I)V

    .line 69
    sget v2, Lwnx;->a:I

    .line 70
    invoke-static {}, Lwmz;->b()Lwnp;

    move-result-object v2

    new-instance v3, Lyaj;

    invoke-direct {v3, v2, v0, v12}, Lyaj;-><init>(Lwnp;Lyah;I)V

    .line 71
    sget v0, Lyab;->c:I

    iget-object v0, v1, Lubk;->g:Ljava/util/concurrent/Executor;

    .line 72
    new-instance v1, Lxzz;

    invoke-direct {v1, v6, v3}, Lxzz;-><init>(Lycb;Lyah;)V

    .line 73
    invoke-static {v0, v1}, Lxku;->ab(Ljava/util/concurrent/Executor;Lxzq;)Ljava/util/concurrent/Executor;

    move-result-object v0

    invoke-interface {v6, v1, v0}, Lycb;->b(Ljava/lang/Runnable;Ljava/util/concurrent/Executor;)V

    goto :goto_4

    :pswitch_9
    iget-object v1, v0, Llay;->c:Ljava/lang/Object;

    check-cast v1, Luce;

    iget-object v3, v1, Luce;->a:Ltxx;

    .line 74
    move-object/from16 v8, p1

    check-cast v8, Lwys;

    iget-boolean v5, v3, Ltxx;->f:Z

    iget-object v2, v0, Llay;->b:Ljava/lang/Object;

    iget-object v4, v1, Luce;->b:Ltxq;

    iget-object v0, v0, Llay;->a:Ljava/lang/Object;

    check-cast v0, Ltxk;

    iget-boolean v7, v0, Ltxk;->b:Z

    check-cast v2, Ltyt;

    const/4 v6, 0x0

    .line 75
    invoke-virtual/range {v2 .. v7}, Ltyt;->d(Ltxx;Ltxq;ZZZ)Lycb;

    move-result-object v0

    new-instance v1, Lqfv;

    invoke-direct {v1, v8, v10}, Lqfv;-><init>(Ljava/lang/Object;I)V

    .line 76
    sget v3, Lwnx;->a:I

    .line 77
    invoke-static {}, Lwmz;->b()Lwnp;

    move-result-object v3

    new-instance v4, Lwnv;

    invoke-direct {v4, v3, v1}, Lwnv;-><init>(Lwnp;Lwqz;)V

    new-instance v1, Lyaa;

    .line 78
    invoke-direct {v1, v0, v4}, Lyaa;-><init>(Lycb;Lwqz;)V

    iget-object v2, v2, Ltyt;->e:Ljava/util/concurrent/Executor;

    .line 79
    invoke-static {v2, v1}, Lxku;->ab(Ljava/util/concurrent/Executor;Lxzq;)Ljava/util/concurrent/Executor;

    move-result-object v2

    invoke-interface {v0, v1, v2}, Lycb;->b(Ljava/lang/Runnable;Ljava/util/concurrent/Executor;)V

    :goto_4
    move-object v0, v1

    return-object v0

    :pswitch_a
    iget-object v1, v0, Llay;->c:Ljava/lang/Object;

    move-object v3, v1

    check-cast v3, Ltfz;

    iget-object v4, v3, Ltfz;->g:Ljava/util/Locale;

    iget-object v5, v0, Llay;->b:Ljava/lang/Object;

    check-cast v5, Lsse;

    iget-object v6, v5, Lsse;->a:Lkxw;

    .line 80
    move-object/from16 v9, p1

    check-cast v9, Lwze;

    .line 81
    invoke-static {v6, v4, v9}, Ltfp;->a(Lkxw;Ljava/util/Locale;Lwze;)Lkxw;

    move-result-object v6

    iget-object v10, v5, Lsse;->b:Lkxw;

    .line 82
    invoke-static {v10, v4, v9}, Ltfp;->a(Lkxw;Ljava/util/Locale;Lwze;)Lkxw;

    move-result-object v4

    iget-object v9, v5, Lsse;->e:Lj$/util/Optional;

    iget-object v10, v5, Lsse;->d:Ladog;

    iget-object v5, v5, Lsse;->c:Lssh;

    .line 83
    invoke-static {v6, v4, v5, v10, v9}, Lsse;->r(Lkxw;Lkxw;Lssh;Ladog;Lj$/util/Optional;)Lsse;

    move-result-object v4

    iget-object v5, v4, Lsse;->d:Ladog;

    iget-object v6, v3, Ltfz;->f:Ltev;

    .line 84
    invoke-interface {v6, v5}, Ltev;->n(Ladog;)V

    iget-object v5, v3, Ltfz;->y:Lacjv;

    iget-object v5, v5, Lacjv;->a:Ljava/lang/Object;

    check-cast v5, Lsqf;

    iget-object v5, v5, Lsqf;->l:Ljava/util/concurrent/atomic/AtomicBoolean;

    .line 85
    invoke-virtual {v5, v12}, Ljava/util/concurrent/atomic/AtomicBoolean;->getAndSet(Z)Z

    iget-object v0, v0, Llay;->a:Ljava/lang/Object;

    check-cast v0, Lspx;

    iget-object v0, v0, Lspx;->a:Lkxw;

    iget v5, v0, Lkxw;->f:I

    invoke-static {v5}, Labkn;->b(I)Labkn;

    move-result-object v5

    if-nez v5, :cond_7

    sget-object v5, Labkn;->a:Labkn;

    :cond_7
    move-object v15, v5

    iget-object v14, v3, Ltfz;->b:Ljava/lang/String;

    iget-object v13, v3, Ltfz;->w:Lya;

    iget-object v5, v4, Lsse;->a:Lkxw;

    iget-object v9, v4, Lsse;->b:Lkxw;

    iget-object v10, v3, Ltfz;->s:Ltki;

    iget-object v0, v0, Lkxw;->d:Laaxu;

    const-string v18, ""

    move-object/from16 v20, v0

    move-object/from16 v16, v5

    move-object/from16 v17, v9

    move-object/from16 v19, v10

    .line 86
    invoke-virtual/range {v13 .. v20}, Lya;->s(Ljava/lang/String;Labkn;Lkxw;Lkxw;Ljava/lang/String;Ltki;Ljava/util/List;)V

    move-object/from16 v0, v17

    .line 87
    invoke-static {v4}, Ltki;->r(Lsse;)Ltki;

    move-result-object v5

    invoke-virtual {v3, v5}, Ltfz;->l(Ltki;)V

    .line 88
    invoke-virtual/range {v16 .. v16}, Laaxe;->q()Laawz;

    move-result-object v5

    iget-object v0, v0, Lkxw;->c:Laaxu;

    .line 89
    invoke-virtual {v5, v0}, Laawz;->ai(Ljava/lang/Iterable;)V

    .line 90
    invoke-virtual {v5}, Laawz;->J()Laaxe;

    move-result-object v0

    check-cast v0, Lkxw;

    iget-object v5, v3, Ltfz;->e:Ltad;

    .line 91
    invoke-interface {v5, v0, v12}, Ltad;->z(Lkxw;Z)V

    iget-object v0, v4, Lsse;->e:Lj$/util/Optional;

    .line 92
    invoke-virtual {v0}, Lj$/util/Optional;->isPresent()Z

    move-result v4

    if-eqz v4, :cond_9

    .line 93
    invoke-virtual {v0}, Lj$/util/Optional;->get()Ljava/lang/Object;

    move-result-object v0

    sget-object v4, Ltfz;->a:Lxhg;

    invoke-virtual {v4}, Lxgw;->b()Lxhu;

    move-result-object v5

    .line 94
    check-cast v5, Lxhd;

    const-string v9, "com/google/android/libraries/inputmethod/voice/smartdictation/service/oration/OrationEventProcessor"

    const-string v10, "handleSuffixCommand"

    const-string v11, "OrationEventProcessor.java"

    const/16 v13, 0x1d0

    invoke-interface {v5, v9, v10, v13, v11}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    move-result-object v5

    check-cast v5, Lxhd;

    .line 95
    move-object v9, v0

    check-cast v9, Letw;

    iget-object v10, v9, Letw;->b:Ljava/lang/String;

    const-string v13, "#handleSuffixCommand Label: %s [SD]"

    .line 96
    invoke-interface {v5, v13, v10}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 97
    invoke-static {v9}, Ltfz;->a(Letw;)Lkzn;

    move-result-object v5

    invoke-interface {v6, v5}, Ltev;->j(Lkzn;)V

    iget-object v5, v3, Ltfz;->i:Lycf;

    new-instance v6, Ltft;

    invoke-direct {v6, v1, v0, v8, v2}, Ltft;-><init>(Ljava/lang/Object;Ljava/lang/Object;I[B)V

    .line 98
    invoke-interface {v5, v6}, Lycf;->execute(Ljava/lang/Runnable;)V

    .line 99
    iget-boolean v0, v9, Letw;->d:Z

    if-nez v0, :cond_8

    invoke-virtual {v4}, Lxgw;->b()Lxhu;

    move-result-object v0

    .line 100
    check-cast v0, Lxhd;

    const-string v1, "com/google/android/libraries/inputmethod/voice/smartdictation/service/oration/OrationEventProcessor"

    const-string v2, "handleSuffixCommand"

    const/16 v3, 0x1d4

    invoke-interface {v0, v1, v2, v3, v11}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    move-result-object v0

    check-cast v0, Lxhd;

    const-string v1, "Suffix command execution is disabled [SD]"

    invoke-interface {v0, v1}, Lxhd;->t(Ljava/lang/String;)V

    .line 101
    sget-object v0, Lybx;->a:Lycb;

    return-object v0

    :cond_8
    iget-object v0, v3, Ltfz;->j:Lsta;

    .line 102
    iget-object v2, v9, Letw;->c:Ljava/lang/String;

    .line 103
    invoke-virtual {v3}, Ltfz;->c()Lssy;

    move-result-object v3

    .line 104
    invoke-interface {v0, v2, v3, v12}, Lsta;->b(Ljava/lang/String;Lssy;Z)Lycb;

    move-result-object v0

    .line 105
    invoke-static {v0}, Lybv;->v(Lycb;)Lybv;

    move-result-object v0

    new-instance v2, Lsrt;

    invoke-direct {v2, v1, v7}, Lsrt;-><init>(Ljava/lang/Object;I)V

    .line 106
    invoke-virtual {v0, v2, v5}, Lybv;->x(Lyah;Ljava/util/concurrent/Executor;)Lybv;

    move-result-object v0

    return-object v0

    .line 107
    :cond_9
    sget-object v0, Lybx;->a:Lycb;

    return-object v0

    .line 108
    :pswitch_b
    move-object/from16 v1, p1

    check-cast v1, Ljava/lang/Void;

    iget-object v1, v0, Llay;->c:Ljava/lang/Object;

    check-cast v1, Lj$/util/Optional;

    .line 109
    invoke-virtual {v1}, Lj$/util/Optional;->get()Ljava/lang/Object;

    move-result-object v1

    check-cast v1, Lstd;

    iget-object v2, v0, Llay;->a:Ljava/lang/Object;

    iget-object v0, v0, Llay;->b:Ljava/lang/Object;

    check-cast v0, Ltfz;

    check-cast v2, Lspx;

    const-string v3, ""

    .line 110
    invoke-virtual {v0, v3, v1, v2}, Ltfz;->e(Ljava/lang/String;Lstd;Lspx;)Lycb;

    move-result-object v0

    return-object v0

    .line 111
    :pswitch_c
    move-object/from16 v1, p1

    check-cast v1, Ljava/lang/Boolean;

    iget-object v1, v0, Llay;->a:Ljava/lang/Object;

    check-cast v1, Lstd;

    iget-object v2, v1, Lstd;->b:Lssx;

    .line 112
    invoke-interface {v2}, Lssx;->a()I

    move-result v3

    iget-object v5, v0, Llay;->c:Ljava/lang/Object;

    iget-object v0, v0, Llay;->b:Ljava/lang/Object;

    if-ne v3, v4, :cond_a

    check-cast v0, Ltfz;

    iget-object v0, v0, Ltfz;->e:Ltad;

    iget v1, v1, Lstd;->e:I

    .line 113
    invoke-interface {v0, v5, v1}, Ltad;->C(Ljava/util/List;I)V

    .line 114
    sget-object v0, Lybx;->a:Lycb;

    return-object v0

    .line 115
    :cond_a
    invoke-interface {v2}, Lssx;->a()I

    move-result v2

    if-ne v2, v12, :cond_b

    move-object v2, v0

    check-cast v2, Ltfz;

    iget-object v2, v2, Ltfz;->e:Ltad;

    iget v1, v1, Lstd;->e:I

    .line 116
    invoke-interface {v2, v5, v1}, Ltad;->B(Ljava/util/List;I)V

    :cond_b
    check-cast v0, Ltfz;

    iget-object v0, v0, Ltfz;->x:Lacjv;

    .line 117
    invoke-virtual {v0}, Lacjv;->p()Lycb;

    move-result-object v0

    return-object v0

    .line 118
    :pswitch_d
    move-object/from16 v1, p1

    check-cast v1, Ljava/lang/Void;

    new-instance v1, Lnsf;

    iget-object v3, v0, Llay;->b:Ljava/lang/Object;

    const/16 v2, 0xb

    invoke-direct {v1, v3, v2}, Lnsf;-><init>(Ljava/lang/Object;I)V

    move-object v2, v3

    check-cast v2, Lszy;

    iget-object v2, v2, Lszy;->g:Lszu;

    .line 119
    invoke-static {v2, v1}, Lszy;->q(Lszu;Ljava/util/function/Supplier;)Lycb;

    move-result-object v1

    iget-object v5, v0, Llay;->a:Ljava/lang/Object;

    iget-object v4, v0, Llay;->c:Ljava/lang/Object;

    new-instance v2, Llay;

    const/4 v6, 0x5

    const/4 v7, 0x0

    invoke-direct/range {v2 .. v7}, Llay;-><init>(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;I[C)V

    sget-object v0, Lyav;->a:Lyav;

    .line 120
    invoke-static {v1, v2, v0}, Lyab;->g(Lycb;Lyah;Ljava/util/concurrent/Executor;)Lycb;

    move-result-object v0

    return-object v0

    .line 121
    :pswitch_e
    move-object/from16 v1, p1

    check-cast v1, Lj$/util/Optional;

    .line 122
    invoke-virtual {v1}, Lj$/util/Optional;->isPresent()Z

    move-result v2

    if-eqz v2, :cond_c

    .line 123
    invoke-static {v1}, Lxku;->ai(Ljava/lang/Object;)Lycb;

    move-result-object v0

    return-object v0

    :cond_c
    iget-object v1, v0, Llay;->a:Ljava/lang/Object;

    iget-object v2, v0, Llay;->c:Ljava/lang/Object;

    iget-object v0, v0, Llay;->b:Ljava/lang/Object;

    move-object v3, v0

    check-cast v3, Lszy;

    iget-object v4, v3, Lszy;->d:Labso;

    .line 124
    invoke-interface {v4}, Labso;->get()Ljava/lang/Object;

    move-result-object v4

    check-cast v4, Ltfc;

    check-cast v2, Ltjn;

    iget-object v2, v2, Ltjn;->b:Ljava/util/Locale;

    check-cast v1, Lesx;

    .line 125
    invoke-virtual {v4, v2, v1}, Ltfc;->d(Ljava/util/Locale;Lesx;)Z

    move-result v1

    if-nez v1, :cond_d

    .line 126
    invoke-static {}, Lj$/util/Optional;->empty()Lj$/util/Optional;

    move-result-object v0

    invoke-static {v0}, Lxku;->ai(Ljava/lang/Object;)Lycb;

    move-result-object v0

    return-object v0

    :cond_d
    iget-object v1, v3, Lszy;->i:Lszu;

    new-instance v2, Lnsf;

    invoke-direct {v2, v0, v7}, Lnsf;-><init>(Ljava/lang/Object;I)V

    .line 127
    invoke-static {v1, v2}, Lszy;->q(Lszu;Ljava/util/function/Supplier;)Lycb;

    move-result-object v0

    return-object v0

    .line 128
    :pswitch_f
    move-object/from16 v1, p1

    check-cast v1, Lwyx;

    iget-object v2, v0, Llay;->c:Ljava/lang/Object;

    check-cast v2, Ljava/util/concurrent/atomic/AtomicReference;

    .line 129
    invoke-virtual {v2, v1}, Ljava/util/concurrent/atomic/AtomicReference;->set(Ljava/lang/Object;)V

    iget-object v2, v0, Llay;->a:Ljava/lang/Object;

    check-cast v2, Laalr;

    iget-object v2, v2, Laalr;->c:Ljava/lang/Object;

    .line 130
    invoke-interface {v2, v1}, Ltaa;->l(Lwyx;)Lwyx;

    move-result-object v2

    iget-object v0, v0, Llay;->b:Ljava/lang/Object;

    .line 131
    invoke-interface {v0, v1, v2}, Lszv;->j(Lwyx;Lwyx;)Lycb;

    move-result-object v0

    return-object v0

    .line 132
    :pswitch_10
    move-object/from16 v1, p1

    check-cast v1, Lwyx;

    .line 133
    invoke-virtual {v1}, Lwyx;->isEmpty()Z

    move-result v1

    if-eqz v1, :cond_e

    .line 134
    invoke-static {}, Lj$/util/Optional;->empty()Lj$/util/Optional;

    move-result-object v0

    invoke-static {v0}, Lxku;->ai(Ljava/lang/Object;)Lycb;

    move-result-object v0

    return-object v0

    :cond_e
    iget-object v1, v0, Llay;->c:Ljava/lang/Object;

    iget-object v2, v0, Llay;->b:Ljava/lang/Object;

    iget-object v0, v0, Llay;->a:Ljava/lang/Object;

    check-cast v0, Laalr;

    check-cast v2, Ltaq;

    .line 135
    invoke-virtual {v0, v2, v1}, Laalr;->j(Ltaq;Lycb;)Lycb;

    move-result-object v0

    new-instance v1, Lspc;

    invoke-direct {v1, v8}, Lspc;-><init>(I)V

    sget-object v2, Lyav;->a:Lyav;

    .line 136
    invoke-static {v0, v1, v2}, Lyab;->f(Lycb;Lwqz;Ljava/util/concurrent/Executor;)Lycb;

    move-result-object v0

    return-object v0

    .line 137
    :pswitch_11
    move-object/from16 v1, p1

    check-cast v1, Ljava/lang/Boolean;

    sget-object v1, Lsra;->a:Lxhg;

    invoke-virtual {v1}, Lxgw;->b()Lxhu;

    move-result-object v1

    .line 138
    check-cast v1, Lxhd;

    const-string v2, "com/google/android/libraries/inputmethod/voice/smartdictation/service/execution/ClientOpExecutor"

    const-string v3, "execute"

    const/16 v4, 0x57

    const-string v5, "ClientOpExecutor.java"

    invoke-interface {v1, v2, v3, v4, v5}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    move-result-object v1

    check-cast v1, Lxhd;

    iget-object v2, v0, Llay;->c:Ljava/lang/Object;

    check-cast v2, Lwoh;

    const-string v3, "Executing: %s [SD]"

    iget-object v4, v2, Lwoh;->c:Ljava/lang/String;

    invoke-interface {v1, v3, v4}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    iget-object v1, v2, Lwoh;->c:Ljava/lang/String;

    iget-object v3, v0, Llay;->a:Ljava/lang/Object;

    check-cast v3, Lsra;

    iget-object v3, v3, Lsra;->c:Lwze;

    .line 139
    invoke-virtual {v3, v1}, Lwze;->get(Ljava/lang/Object;)Ljava/lang/Object;

    move-result-object v1

    check-cast v1, Lsrq;

    if-nez v1, :cond_f

    new-instance v0, Ljava/lang/IllegalArgumentException;

    iget-object v1, v2, Lwoh;->c:Ljava/lang/String;

    invoke-static {v1}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    move-result-object v1

    const-string v2, "Unsupported ClientOp: "

    invoke-virtual {v2, v1}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    move-result-object v1

    .line 140
    invoke-direct {v0, v1}, Ljava/lang/IllegalArgumentException;-><init>(Ljava/lang/String;)V

    .line 141
    invoke-static {v0}, Lxku;->ah(Ljava/lang/Throwable;)Lycb;

    move-result-object v0

    return-object v0

    :cond_f
    iget-object v0, v0, Llay;->b:Ljava/lang/Object;

    check-cast v0, Lsrc;

    .line 142
    invoke-interface {v1, v0}, Lsrq;->a(Lsrc;)Lvgg;

    move-result-object v0

    .line 143
    invoke-interface {v0, v2}, Lvgg;->a(Lwoh;)Lycb;

    move-result-object v0

    return-object v0

    .line 144
    :pswitch_12
    move-object/from16 v1, p1

    check-cast v1, Ljava/lang/Long;

    .line 145
    invoke-virtual {v1}, Ljava/lang/Long;->longValue()J

    move-result-wide v2

    cmp-long v2, v2, v5

    if-gtz v2, :cond_10

    .line 146
    sget-object v0, Lybx;->a:Lycb;

    return-object v0

    :cond_10
    iget-object v2, v0, Llay;->b:Ljava/lang/Object;

    iget-object v3, v0, Llay;->c:Ljava/lang/Object;

    iget-object v0, v0, Llay;->a:Ljava/lang/Object;

    check-cast v3, Ljava/net/URI;

    .line 147
    invoke-virtual {v3}, Ljava/net/URI;->toString()Ljava/lang/String;

    move-result-object v3

    new-array v4, v9, [Ljava/lang/Object;

    aput-object v1, v4, v11

    aput-object v3, v4, v12

    move-object v3, v0

    check-cast v3, Llba;

    iget-object v5, v3, Llba;->j:Llbk;

    const-string v6, "Existing bytes found. numExistingBytes=%d, uri=%s"

    .line 148
    invoke-virtual {v5, v6, v4}, Llbk;->a(Ljava/lang/String;[Ljava/lang/Object;)V

    iget-object v4, v3, Llba;->d:Llaw;

    new-instance v5, Lvnl;

    iget-object v4, v4, Llaw;->f:Lvnn;

    invoke-direct {v5, v4, v9}, Lvnl;-><init>(Ljava/lang/Object;I)V

    iget-object v6, v4, Lvnn;->b:Ljava/util/concurrent/Executor;

    iget-object v4, v4, Lvnn;->c:Lybg;

    .line 149
    invoke-virtual {v4, v5, v6}, Lybg;->b(Lyag;Ljava/util/concurrent/Executor;)Lycb;

    move-result-object v4

    new-instance v5, Llay;

    invoke-direct {v5, v0, v2, v1, v11}, Llay;-><init>(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;I)V

    iget-object v0, v3, Llba;->e:Ljava/util/concurrent/Executor;

    .line 150
    invoke-static {v4, v5, v0}, Lyab;->g(Lycb;Lyah;Ljava/util/concurrent/Executor;)Lycb;

    move-result-object v0

    goto :goto_6

    :pswitch_13
    iget-object v1, v0, Llay;->a:Ljava/lang/Object;

    .line 151
    move-object/from16 v2, p1

    check-cast v2, Llav;

    :try_start_0
    iget-object v3, v2, Llav;->a:Ljava/lang/String;

    iget-wide v7, v2, Llav;->b:J

    invoke-virtual {v3}, Ljava/lang/String;->isEmpty()Z

    move-result v2

    if-eqz v2, :cond_11

    cmp-long v2, v7, v5

    if-lez v2, :cond_12

    .line 152
    sget-object v2, Llba;->c:Ljava/lang/Object;

    .line 153
    monitor-enter v2
    :try_end_0
    .catch Ljava/lang/IllegalArgumentException; {:try_start_0 .. :try_end_0} :catch_0

    :try_start_1
    sget-object v3, Llba;->b:Ljava/text/SimpleDateFormat;

    new-instance v4, Ljava/util/Date;

    sget-object v5, Ljava/util/concurrent/TimeUnit;->SECONDS:Ljava/util/concurrent/TimeUnit;

    .line 154
    invoke-virtual {v5, v7, v8}, Ljava/util/concurrent/TimeUnit;->toMillis(J)J

    move-result-wide v5

    invoke-direct {v4, v5, v6}, Ljava/util/Date;-><init>(J)V

    invoke-virtual {v3, v4}, Ljava/text/SimpleDateFormat;->format(Ljava/util/Date;)Ljava/lang/String;

    move-result-object v3

    monitor-exit v2
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 155
    :cond_11
    iget-object v2, v0, Llay;->c:Ljava/lang/Object;

    iget-object v0, v0, Llay;->b:Ljava/lang/Object;

    check-cast v1, Llba;

    iget-object v1, v1, Llba;->i:Ljava/util/concurrent/atomic/AtomicBoolean;

    .line 156
    invoke-virtual {v1, v12}, Ljava/util/concurrent/atomic/AtomicBoolean;->set(Z)V

    new-instance v1, Ljava/lang/StringBuilder;

    const-string v4, "bytes="

    .line 157
    invoke-direct {v1, v4}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    invoke-virtual {v1, v2}, Ljava/lang/StringBuilder;->append(Ljava/lang/Object;)Ljava/lang/StringBuilder;

    const/16 v2, 0x2d

    invoke-virtual {v1, v2}, Ljava/lang/StringBuilder;->append(C)Ljava/lang/StringBuilder;

    invoke-virtual {v1}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    move-result-object v1

    const-string v2, "Range"

    invoke-interface {v0, v2, v1}, Llbr;->b(Ljava/lang/String;Ljava/lang/String;)V

    const-string v1, "If-Range"

    .line 158
    invoke-interface {v0, v1, v3}, Llbr;->b(Ljava/lang/String;Ljava/lang/String;)V

    .line 159
    sget-object v0, Lybx;->a:Lycb;

    goto :goto_6

    .line 160
    :goto_5
    :try_start_2
    monitor-exit v2
    :try_end_2
    .catchall {:try_start_2 .. :try_end_2} :catchall_0

    :try_start_3
    throw v0

    :catchall_0
    move-exception v0

    goto :goto_5

    .line 161
    :cond_12
    new-instance v0, Ljava/lang/IllegalArgumentException;

    .line 162
    invoke-direct {v0}, Ljava/lang/IllegalArgumentException;-><init>()V

    throw v0
    :try_end_3
    .catch Ljava/lang/IllegalArgumentException; {:try_start_3 .. :try_end_3} :catch_0

    .line 163
    :catch_0
    check-cast v1, Llba;

    iget-object v0, v1, Llba;->j:Llbk;

    const-string v2, "Missing destination metadata; clearing destination to avoid corruption"

    new-array v3, v11, [Ljava/lang/Object;

    .line 164
    invoke-virtual {v0, v2, v3}, Llbk;->a(Ljava/lang/String;[Ljava/lang/Object;)V

    iget-object v0, v1, Llba;->d:Llaw;

    iget-object v0, v0, Llaw;->f:Lvnn;

    .line 165
    invoke-virtual {v0}, Lvnn;->a()Lycb;

    move-result-object v0

    :goto_6
    return-object v0

    .line 166
    :cond_13
    new-instance v0, Ljava/io/IOException;

    const-string v1, "Subscribing to group failed"

    .line 167
    invoke-direct {v0, v1}, Ljava/io/IOException;-><init>(Ljava/lang/String;)V

    throw v0

    nop

    :pswitch_data_0
    .packed-switch 0x0
        :pswitch_13
        :pswitch_12
        :pswitch_11
        :pswitch_10
        :pswitch_f
        :pswitch_e
        :pswitch_d
        :pswitch_c
        :pswitch_b
        :pswitch_a
        :pswitch_9
        :pswitch_8
        :pswitch_7
        :pswitch_6
        :pswitch_5
        :pswitch_4
        :pswitch_3
        :pswitch_2
        :pswitch_1
        :pswitch_0
    .end packed-switch
.end method
