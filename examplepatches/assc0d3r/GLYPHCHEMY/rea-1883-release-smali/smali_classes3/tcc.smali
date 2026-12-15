.class public final synthetic Ltcc;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lyah;


# instance fields
.field private final synthetic $cid:I

.field public final synthetic a:Ljava/lang/Object;

.field public final synthetic b:Ljava/lang/Object;


# direct methods
.method public synthetic constructor <init>(Ljava/lang/Object;Ljava/lang/Object;I)V
    .locals 0

    .line 1
    iput p3, p0, Ltcc;->$cid:I

    .line 2
    .line 3
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    iput-object p1, p0, Ltcc;->b:Ljava/lang/Object;

    .line 7
    .line 8
    iput-object p2, p0, Ltcc;->a:Ljava/lang/Object;

    .line 9
    .line 10
    return-void
.end method

.method public synthetic constructor <init>(Ljava/lang/Object;Ljava/lang/Object;I[B)V
    .locals 0

    .line 11
    iput p3, p0, Ltcc;->$cid:I

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iput-object p1, p0, Ltcc;->a:Ljava/lang/Object;

    iput-object p2, p0, Ltcc;->b:Ljava/lang/Object;

    return-void
.end method


# virtual methods
.method public final a(Ljava/lang/Object;)Lycb;
    .locals 22

    move-object/from16 v0, p0

    .line 1
    iget v1, v0, Ltcc;->$cid:I

    const/16 v2, 0x8

    const/4 v3, 0x4

    const/4 v4, 0x0

    const/4 v5, 0x2

    const/4 v6, 0x0

    const/4 v7, 0x1

    packed-switch v1, :pswitch_data_0

    move-object/from16 v1, p1

    check-cast v1, Ltxq;

    if-eqz v1, :cond_1b

    iget-object v2, v0, Ltcc;->b:Ljava/lang/Object;

    iget-object v0, v0, Ltcc;->a:Ljava/lang/Object;

    new-instance v3, Luce;

    check-cast v2, Ltxx;

    .line 2
    invoke-direct {v3, v2, v1}, Luce;-><init>(Ltxx;Ltxq;)V

    .line 3
    invoke-interface {v0, v3}, Lyah;->a(Ljava/lang/Object;)Lycb;

    move-result-object v0

    return-object v0

    .line 4
    :pswitch_0
    iget-object v1, v0, Ltcc;->a:Ljava/lang/Object;

    check-cast v1, Lubv;

    iget-object v2, v1, Lubv;->j:Ljava/lang/Object;

    .line 5
    move-object/from16 v3, p1

    check-cast v3, Lwrk;

    iget-object v0, v0, Ltcc;->b:Ljava/lang/Object;

    check-cast v0, Ltxx;

    .line 6
    invoke-interface {v2, v0}, Luau;->i(Ltxx;)Lycb;

    move-result-object v0

    new-instance v2, Luam;

    invoke-direct {v2, v3, v6}, Luam;-><init>(Ljava/lang/Object;I)V

    .line 7
    invoke-virtual {v1, v0, v2}, Lubv;->y(Lycb;Lwqz;)Lycb;

    move-result-object v0

    return-object v0

    .line 8
    :pswitch_1
    move-object/from16 v1, p1

    check-cast v1, Ltxq;

    if-nez v1, :cond_0

    iget-object v0, v0, Ltcc;->b:Ljava/lang/Object;

    .line 9
    invoke-static {}, Ltxe;->a()Ltxc;

    move-result-object v1

    sget-object v2, Ltxd;->q:Ltxd;

    iput-object v2, v1, Ltxc;->a:Ltxd;

    check-cast v0, Ltxx;

    iget-object v0, v0, Ltxx;->c:Ljava/lang/String;

    invoke-static {v0}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    move-result-object v0

    const-string v2, "Nothing to download for file group: "

    invoke-virtual {v2, v0}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    move-result-object v0

    iput-object v0, v1, Ltxc;->b:Ljava/lang/String;

    .line 10
    invoke-virtual {v1}, Ltxc;->a()Ltxe;

    move-result-object v0

    .line 11
    invoke-static {v0}, Lxku;->ah(Ljava/lang/Throwable;)Lycb;

    move-result-object v0

    return-object v0

    :cond_0
    iget-object v0, v0, Ltcc;->a:Ljava/lang/Object;

    check-cast v0, Ljava/util/concurrent/atomic/AtomicReference;

    .line 12
    invoke-virtual {v0, v1}, Ljava/util/concurrent/atomic/AtomicReference;->set(Ljava/lang/Object;)V

    .line 13
    invoke-static {v1}, Lxku;->ai(Ljava/lang/Object;)Lycb;

    move-result-object v0

    return-object v0

    .line 14
    :pswitch_2
    move-object/from16 v1, p1

    check-cast v1, Ltxq;

    if-nez v1, :cond_1

    .line 15
    sget-object v0, Lybx;->a:Lycb;

    return-object v0

    :cond_1
    iget-object v1, v0, Ltcc;->b:Ljava/lang/Object;

    iget-object v0, v0, Ltcc;->a:Ljava/lang/Object;

    check-cast v1, Ltxx;

    iget-object v2, v1, Ltxx;->c:Ljava/lang/String;

    iget-object v2, v1, Ltxx;->d:Ljava/lang/String;

    .line 16
    sget v2, Lucy;->a:I

    check-cast v0, Lubv;

    iget-object v2, v0, Lubv;->j:Ljava/lang/Object;

    .line 17
    invoke-interface {v2, v1}, Luau;->i(Ltxx;)Lycb;

    move-result-object v1

    new-instance v2, Ltir;

    invoke-direct {v2, v3}, Ltir;-><init>(I)V

    .line 18
    invoke-virtual {v0, v1, v2}, Lubv;->z(Lycb;Lyah;)Lycb;

    move-result-object v0

    return-object v0

    .line 19
    :pswitch_3
    move-object/from16 v1, p1

    check-cast v1, Lxaf;

    new-instance v3, Ljava/util/ArrayList;

    .line 20
    invoke-direct {v3}, Ljava/util/ArrayList;-><init>()V

    iget-object v4, v0, Ltcc;->b:Ljava/lang/Object;

    check-cast v4, Ltxq;

    iget-object v5, v4, Ltxq;->o:Laaxu;

    .line 21
    invoke-interface {v5}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    move-result-object v5

    :goto_0
    iget-object v8, v0, Ltcc;->a:Ljava/lang/Object;

    invoke-interface {v5}, Ljava/util/Iterator;->hasNext()Z

    move-result v9

    if-eqz v9, :cond_4

    invoke-interface {v5}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    move-result-object v9

    check-cast v9, Ltxn;

    iget-object v10, v9, Ltxn;->d:Ljava/lang/String;

    const-string v11, "file"

    const-string v12, "asset"

    .line 22
    invoke-static {v11, v12}, Lxaf;->q(Ljava/lang/Object;Ljava/lang/Object;)Lxaf;

    move-result-object v11

    .line 23
    invoke-static {v10, v11}, Lvki;->aa(Ljava/lang/String;Lxaf;)Z

    move-result v10

    if-nez v10, :cond_3

    iget v10, v4, Ltxq;->j:I

    invoke-static {v10}, La;->at(I)I

    move-result v10

    if-nez v10, :cond_2

    move v10, v7

    .line 24
    :cond_2
    invoke-static {v9, v10}, Lvki;->an(Ltxn;I)Ltya;

    move-result-object v9

    .line 25
    invoke-virtual {v1, v9}, Lxaf;->contains(Ljava/lang/Object;)Z

    move-result v10

    if-nez v10, :cond_3

    check-cast v8, Lubv;

    iget-object v8, v8, Lubv;->f:Ljava/lang/Object;

    check-cast v8, Lubv;

    .line 26
    invoke-virtual {v8, v9}, Lubv;->a(Ltya;)Lycb;

    move-result-object v8

    .line 27
    invoke-interface {v3, v8}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    :cond_3
    goto :goto_0

    :cond_4
    new-instance v0, Lucg;

    new-instance v1, Laccp;

    .line 28
    invoke-static {v3}, Lwyx;->j(Ljava/lang/Iterable;)Lwyx;

    move-result-object v3

    invoke-direct {v1, v6, v3}, Laccp;-><init>(ZLwyx;)V

    invoke-direct {v0, v1}, Lucg;-><init>(Ljava/lang/Object;)V

    new-instance v1, Llai;

    invoke-direct {v1, v2}, Llai;-><init>(I)V

    check-cast v8, Lubv;

    iget-object v2, v8, Lubv;->e:Ljava/lang/Object;

    .line 29
    invoke-virtual {v0, v1, v2}, Lucg;->x(Ljava/util/concurrent/Callable;Ljava/util/concurrent/Executor;)Lycb;

    move-result-object v0

    return-object v0

    .line 30
    :pswitch_4
    move-object/from16 v1, p1

    check-cast v1, Ltxq;

    iget-object v2, v0, Ltcc;->b:Ljava/lang/Object;

    if-eqz v1, :cond_6

    move-object v3, v2

    check-cast v3, Ltxq;

    iget-object v3, v3, Ltxq;->o:Laaxu;

    iget-object v4, v1, Ltxq;->o:Laaxu;

    .line 31
    invoke-interface {v3, v4}, Ljava/util/List;->equals(Ljava/lang/Object;)Z

    move-result v3

    if-eqz v3, :cond_6

    iget-object v0, v1, Ltxq;->c:Ltxo;

    if-nez v0, :cond_5

    .line 32
    sget-object v0, Ltxo;->a:Ltxo;

    :cond_5
    iget-wide v0, v0, Ltxo;->d:J

    goto :goto_1

    .line 33
    :cond_6
    iget-object v0, v0, Ltcc;->a:Ljava/lang/Object;

    check-cast v0, Lubv;

    iget-object v0, v0, Lubv;->i:Ljava/lang/Object;

    check-cast v0, Lucg;

    .line 34
    invoke-virtual {v0}, Lucg;->d()J

    move-result-wide v0

    .line 35
    :goto_1
    move-object v3, v2

    check-cast v3, Ltxq;

    iget-object v3, v3, Ltxq;->c:Ltxo;

    if-nez v3, :cond_7

    .line 36
    sget-object v3, Ltxo;->a:Ltxo;

    .line 37
    :cond_7
    invoke-virtual {v3}, Laaxe;->q()Laawz;

    move-result-object v3

    .line 38
    invoke-virtual {v3}, Laawz;->O()V

    iget-object v4, v3, Laawz;->b:Laaxe;

    .line 39
    check-cast v4, Ltxo;

    iget v6, v4, Ltxo;->b:I

    or-int/2addr v6, v5

    iput v6, v4, Ltxo;->b:I

    iput-wide v0, v4, Ltxo;->d:J

    .line 40
    invoke-virtual {v3}, Laawz;->J()Laaxe;

    move-result-object v0

    check-cast v0, Ltxo;

    check-cast v2, Laaxe;

    .line 41
    invoke-virtual {v2}, Laaxe;->q()Laawz;

    move-result-object v1

    .line 42
    invoke-virtual {v1}, Laawz;->O()V

    iget-object v2, v1, Laawz;->b:Laaxe;

    .line 43
    check-cast v2, Ltxq;

    .line 44
    invoke-static {v0}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    iput-object v0, v2, Ltxq;->c:Ltxo;

    iget v0, v2, Ltxq;->b:I

    or-int/2addr v0, v7

    iput v0, v2, Ltxq;->b:I

    .line 45
    invoke-virtual {v1}, Laawz;->J()Laaxe;

    move-result-object v0

    check-cast v0, Ltxq;

    if-nez v0, :cond_8

    .line 46
    sget-object v0, Lybx;->a:Lycb;

    return-object v0

    .line 47
    :cond_8
    new-instance v1, Lybx;

    invoke-direct {v1, v0}, Lybx;-><init>(Ljava/lang/Object;)V

    goto/16 :goto_8

    .line 48
    :pswitch_5
    move-object/from16 v1, p1

    check-cast v1, Ljava/lang/Void;

    iget-object v1, v0, Ltcc;->b:Ljava/lang/Object;

    check-cast v1, Lucv;

    iget-object v2, v1, Lucv;->c:Ljava/lang/Object;

    iget-object v0, v0, Ltcc;->a:Ljava/lang/Object;

    .line 49
    invoke-interface {v2, v0}, Luau;->m(Ljava/util/List;)Lycb;

    move-result-object v0

    new-instance v2, Ltir;

    const/4 v3, 0x3

    invoke-direct {v2, v3}, Ltir;-><init>(I)V

    iget-object v1, v1, Lucv;->h:Ljava/lang/Object;

    .line 50
    invoke-static {v0, v2, v1}, Lwcs;->I(Lycb;Lyah;Ljava/util/concurrent/Executor;)Lycb;

    move-result-object v0

    return-object v0

    .line 51
    :pswitch_6
    move-object/from16 v1, p1

    check-cast v1, Ljava/util/List;

    new-instance v12, Ljava/util/ArrayList;

    .line 52
    invoke-direct {v12}, Ljava/util/ArrayList;-><init>()V

    new-instance v15, Ljava/util/ArrayList;

    .line 53
    invoke-direct {v15}, Ljava/util/ArrayList;-><init>()V

    new-instance v10, Ljava/util/concurrent/atomic/AtomicInteger;

    .line 54
    invoke-direct {v10, v6}, Ljava/util/concurrent/atomic/AtomicInteger;-><init>(I)V

    new-instance v2, Ljava/util/ArrayList;

    .line 55
    invoke-direct {v2}, Ljava/util/ArrayList;-><init>()V

    .line 56
    invoke-interface {v1}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    move-result-object v1

    :goto_2
    iget-object v14, v0, Ltcc;->b:Ljava/lang/Object;

    invoke-interface {v1}, Ljava/util/Iterator;->hasNext()Z

    move-result v3

    if-eqz v3, :cond_a

    iget-object v3, v0, Ltcc;->a:Ljava/lang/Object;

    invoke-interface {v1}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    move-result-object v4

    check-cast v4, Ltya;

    .line 57
    invoke-interface {v3, v4}, Ljava/util/Set;->contains(Ljava/lang/Object;)Z

    move-result v3

    if-nez v3, :cond_9

    move-object v3, v14

    check-cast v3, Lucv;

    iget-object v5, v3, Lucv;->d:Ljava/lang/Object;

    .line 58
    invoke-interface {v5, v4}, Lubx;->e(Ltya;)Lycb;

    move-result-object v5

    new-instance v13, Lgaa;

    const/16 v18, 0xc

    const/16 v19, 0x0

    move-object/from16 v16, v4

    move-object/from16 v17, v10

    invoke-direct/range {v13 .. v19}, Lgaa;-><init>(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;I[B)V

    iget-object v3, v3, Lucv;->h:Ljava/lang/Object;

    .line 59
    invoke-static {v5, v13, v3}, Lwcs;->I(Lycb;Lyah;Ljava/util/concurrent/Executor;)Lycb;

    move-result-object v3

    .line 60
    invoke-interface {v2, v3}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    goto :goto_3

    :cond_9
    move-object/from16 v17, v10

    check-cast v14, Lucv;

    iget-object v3, v14, Lucv;->b:Ljava/lang/Object;

    check-cast v3, Lubv;

    .line 61
    invoke-virtual {v3, v4}, Lubv;->d(Ltya;)Lycb;

    move-result-object v3

    new-instance v4, Lszs;

    const/16 v5, 0x14

    invoke-direct {v4, v12, v5}, Lszs;-><init>(Ljava/lang/Object;I)V

    iget-object v5, v14, Lucv;->h:Ljava/lang/Object;

    .line 62
    invoke-static {v3, v4, v5}, Lwcs;->H(Lycb;Lwqz;Ljava/util/concurrent/Executor;)Lycb;

    move-result-object v3

    .line 63
    invoke-interface {v2, v3}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    :goto_3
    move-object/from16 v10, v17

    goto :goto_2

    :cond_a
    move-object v0, v14

    check-cast v0, Lucv;

    iget-object v1, v0, Lucv;->i:Ljava/lang/Object;

    .line 64
    invoke-interface {v1}, Ltxg;->y()V

    new-instance v1, Ljava/util/ArrayList;

    .line 65
    invoke-direct {v1}, Ljava/util/ArrayList;-><init>()V

    iget-object v3, v0, Lucv;->c:Ljava/lang/Object;

    .line 66
    invoke-interface {v3}, Luau;->c()Lycb;

    move-result-object v3

    new-instance v4, Ltci;

    const/4 v5, 0x5

    invoke-direct {v4, v14, v1, v5}, Ltci;-><init>(Ljava/lang/Object;Ljava/lang/Object;I)V

    iget-object v0, v0, Lucv;->h:Ljava/lang/Object;

    .line 67
    invoke-static {v3, v4, v0}, Lwcs;->H(Lycb;Lwqz;Ljava/util/concurrent/Executor;)Lycb;

    move-result-object v1

    new-instance v3, Luam;

    invoke-direct {v3, v12, v7}, Luam;-><init>(Ljava/lang/Object;I)V

    .line 68
    invoke-static {v1, v3, v0}, Lwcs;->H(Lycb;Lwqz;Ljava/util/concurrent/Executor;)Lycb;

    move-result-object v1

    .line 69
    invoke-interface {v2, v1}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 70
    invoke-static {v2}, Lvki;->J(Ljava/lang/Iterable;)Lucg;

    move-result-object v1

    new-instance v8, Lgit;

    const/4 v13, 0x6

    move-object v9, v14

    move-object v11, v15

    invoke-direct/range {v8 .. v13}, Lgit;-><init>(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;I)V

    .line 71
    invoke-virtual {v1, v8, v0}, Lucg;->x(Ljava/util/concurrent/Callable;Ljava/util/concurrent/Executor;)Lycb;

    move-result-object v0

    return-object v0

    .line 72
    :pswitch_7
    move-object/from16 v1, p1

    check-cast v1, Llbb;

    iget-wide v1, v1, Llbb;->a:J

    .line 73
    sget v1, Lucy;->a:I

    iget-object v1, v0, Ltcc;->a:Ljava/lang/Object;

    check-cast v1, Ltzn;

    iget-object v2, v1, Ltzn;->b:Lylb;

    iget-object v0, v0, Ltcc;->b:Ljava/lang/Object;

    check-cast v0, Ltzf;

    iget-object v0, v0, Ltzf;->a:Landroid/net/Uri;

    .line 74
    invoke-virtual {v2, v0}, Lylb;->i(Landroid/net/Uri;)Lycb;

    move-result-object v0

    new-instance v2, Ltir;

    invoke-direct {v2, v5}, Ltir;-><init>(I)V

    iget-object v1, v1, Ltzn;->a:Ljava/util/concurrent/Executor;

    const-class v3, Ljava/lang/Exception;

    .line 75
    invoke-static {v0, v3, v2, v1}, Lwcs;->F(Lycb;Ljava/lang/Class;Lyah;Ljava/util/concurrent/Executor;)Lycb;

    move-result-object v0

    return-object v0

    .line 76
    :pswitch_8
    move-object/from16 v1, p1

    check-cast v1, Ltwi;

    iget-object v1, v0, Ltcc;->a:Ljava/lang/Object;

    check-cast v1, Ltzv;

    iget-object v1, v1, Ltzv;->a:Ljava/lang/String;

    iget-object v0, v0, Ltcc;->b:Ljava/lang/Object;

    check-cast v0, Ltyt;

    iget-object v0, v0, Ltyt;->l:Lysr;

    .line 77
    invoke-virtual {v0, v1}, Lysr;->v(Ljava/lang/String;)Lycb;

    move-result-object v0

    return-object v0

    .line 78
    :pswitch_9
    move-object/from16 v1, p1

    check-cast v1, Ljava/lang/Void;

    iget-object v1, v0, Ltcc;->a:Ljava/lang/Object;

    check-cast v1, Lycc;

    .line 79
    invoke-virtual {v1}, Lycc;->run()V

    iget-object v0, v0, Ltcc;->b:Ljava/lang/Object;

    return-object v0

    .line 80
    :pswitch_a
    move-object/from16 v1, p1

    check-cast v1, Lwze;

    iget-object v2, v0, Ltcc;->a:Ljava/lang/Object;

    .line 81
    invoke-interface {v2}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    move-result-object v2

    :goto_4
    invoke-interface {v2}, Ljava/util/Iterator;->hasNext()Z

    move-result v3

    if-eqz v3, :cond_e

    invoke-interface {v2}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    move-result-object v3

    check-cast v3, Ltxn;

    iget-object v8, v3, Ltxn;->c:Ljava/lang/String;

    iget-wide v9, v3, Ltxn;->e:J

    iget-wide v11, v3, Ltxn;->j:J

    iget v5, v3, Ltxn;->b:I

    and-int/lit16 v5, v5, 0x2000

    if-eqz v5, :cond_c

    iget-object v5, v3, Ltxn;->q:Laavs;

    if-nez v5, :cond_b

    .line 82
    sget-object v5, Laavs;->a:Laavs;

    :cond_b
    move-object v14, v5

    goto :goto_5

    :cond_c
    move-object v14, v4

    .line 83
    :goto_5
    invoke-virtual {v1, v3}, Lwze;->containsKey(Ljava/lang/Object;)Z

    move-result v5

    if-eqz v5, :cond_d

    .line 84
    invoke-virtual {v1, v3}, Lwze;->get(Ljava/lang/Object;)Ljava/lang/Object;

    move-result-object v5

    sget-object v13, Ltxw;->e:Ltxw;

    if-ne v5, v13, :cond_d

    move v15, v7

    goto :goto_6

    :cond_d
    move v15, v6

    :goto_6
    iget-object v5, v0, Ltcc;->b:Ljava/lang/Object;

    const/4 v13, 0x0

    iget-object v3, v3, Ltxn;->g:Ljava/lang/String;

    move-object/from16 v16, v3

    .line 85
    invoke-static/range {v8 .. v16}, Ltyt;->a(Ljava/lang/String;JJLjava/lang/String;Laavs;ZLjava/lang/String;)Ltwh;

    move-result-object v3

    check-cast v5, Laawz;

    .line 86
    invoke-virtual {v5, v3}, Laawz;->aX(Ltwh;)V

    goto :goto_4

    .line 87
    :cond_e
    sget-object v0, Lybx;->a:Lycb;

    return-object v0

    .line 88
    :pswitch_b
    move-object/from16 v1, p1

    check-cast v1, Ltxq;

    move-object v2, v1

    .line 89
    invoke-static {v2}, Ltyt;->l(Ltxq;)Lwrk;

    move-result-object v1

    iget-object v3, v0, Ltcc;->b:Ljava/lang/Object;

    check-cast v3, Ltxf;

    iget-boolean v5, v3, Ltxf;->f:Z

    iget-object v0, v0, Ltcc;->a:Ljava/lang/Object;

    check-cast v0, Ltyt;

    iget-object v6, v0, Ltyt;->c:Lubk;

    iget-object v7, v0, Ltyt;->e:Ljava/util/concurrent/Executor;

    iget-object v8, v0, Ltyt;->j:Lysr;

    move-object v0, v2

    const/4 v2, 0x0

    const/4 v3, 0x2

    const/4 v4, 0x0

    .line 90
    invoke-static/range {v0 .. v8}, Ltyt;->n(Ltxq;Lwrk;Ljava/lang/String;IZZLubk;Ljava/util/concurrent/Executor;Lysr;)Lycb;

    move-result-object v0

    return-object v0

    :pswitch_c
    iget-object v1, v0, Ltcc;->a:Ljava/lang/Object;

    check-cast v1, Ltyt;

    iget-object v2, v1, Ltyt;->c:Lubk;

    .line 91
    move-object/from16 v3, p1

    check-cast v3, Ltxq;

    iget-object v0, v0, Ltcc;->b:Ljava/lang/Object;

    check-cast v0, Ltxx;

    .line 92
    invoke-virtual {v2, v0, v7}, Lubk;->d(Ltxx;Z)Lycb;

    move-result-object v0

    new-instance v2, Lszs;

    const/16 v4, 0x13

    invoke-direct {v2, v3, v4}, Lszs;-><init>(Ljava/lang/Object;I)V

    .line 93
    sget v3, Lwnx;->a:I

    .line 94
    invoke-static {}, Lwmz;->b()Lwnp;

    move-result-object v3

    new-instance v4, Lwnv;

    invoke-direct {v4, v3, v2}, Lwnv;-><init>(Lwnp;Lwqz;)V

    .line 95
    new-instance v2, Lyaa;

    invoke-direct {v2, v0, v4}, Lyaa;-><init>(Lycb;Lwqz;)V

    iget-object v1, v1, Ltyt;->e:Ljava/util/concurrent/Executor;

    .line 96
    invoke-static {v1, v2}, Lxku;->ab(Ljava/util/concurrent/Executor;Lxzq;)Ljava/util/concurrent/Executor;

    move-result-object v1

    invoke-interface {v0, v2, v1}, Lycb;->b(Ljava/lang/Runnable;Ljava/util/concurrent/Executor;)V

    move-object v0, v2

    return-object v0

    .line 97
    :pswitch_d
    move-object/from16 v1, p1

    check-cast v1, Lwyx;

    new-instance v2, Lwys;

    .line 98
    invoke-direct {v2, v3}, Lwym;-><init>(I)V

    .line 99
    new-instance v3, Lybx;

    invoke-direct {v3, v2}, Lybx;-><init>(Ljava/lang/Object;)V

    .line 100
    invoke-interface {v1}, Ljava/util/List;->size()I

    move-result v2

    :goto_7
    iget-object v9, v0, Ltcc;->a:Ljava/lang/Object;

    if-ge v6, v2, :cond_f

    iget-object v11, v0, Ltcc;->b:Ljava/lang/Object;

    invoke-interface {v1, v6}, Ljava/util/List;->get(I)Ljava/lang/Object;

    move-result-object v4

    .line 101
    move-object v10, v4

    check-cast v10, Luce;

    new-instance v8, Llay;

    const/16 v12, 0xa

    const/4 v13, 0x0

    invoke-direct/range {v8 .. v13}, Llay;-><init>(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;I[C)V

    check-cast v9, Ltyt;

    iget-object v4, v9, Ltyt;->e:Ljava/util/concurrent/Executor;

    .line 102
    sget v5, Lwnx;->a:I

    .line 103
    invoke-static {}, Lwmz;->b()Lwnp;

    move-result-object v5

    new-instance v9, Lyaj;

    invoke-direct {v9, v5, v8, v7}, Lyaj;-><init>(Lwnp;Lyah;I)V

    .line 104
    sget v5, Lyab;->c:I

    .line 105
    new-instance v5, Lxzz;

    invoke-direct {v5, v3, v9}, Lxzz;-><init>(Lycb;Lyah;)V

    .line 106
    invoke-static {v4, v5}, Lxku;->ab(Ljava/util/concurrent/Executor;Lxzq;)Ljava/util/concurrent/Executor;

    move-result-object v4

    invoke-interface {v3, v5, v4}, Lycb;->b(Ljava/lang/Runnable;Ljava/util/concurrent/Executor;)V

    add-int/lit8 v6, v6, 0x1

    move-object v3, v5

    goto :goto_7

    :cond_f
    new-instance v0, Lspc;

    const/16 v1, 0x12

    invoke-direct {v0, v1}, Lspc;-><init>(I)V

    check-cast v9, Ltyt;

    iget-object v1, v9, Ltyt;->e:Ljava/util/concurrent/Executor;

    .line 107
    sget v2, Lwnx;->a:I

    .line 108
    invoke-static {}, Lwmz;->b()Lwnp;

    move-result-object v2

    new-instance v4, Lwnv;

    invoke-direct {v4, v2, v0}, Lwnv;-><init>(Lwnp;Lwqz;)V

    .line 109
    sget v0, Lyab;->c:I

    .line 110
    new-instance v0, Lyaa;

    invoke-direct {v0, v3, v4}, Lyaa;-><init>(Lycb;Lwqz;)V

    .line 111
    invoke-static {v1, v0}, Lxku;->ab(Ljava/util/concurrent/Executor;Lxzq;)Ljava/util/concurrent/Executor;

    move-result-object v1

    invoke-interface {v3, v0, v1}, Lycb;->b(Ljava/lang/Runnable;Ljava/util/concurrent/Executor;)V

    return-object v0

    .line 112
    :pswitch_e
    move-object/from16 v1, p1

    check-cast v1, Luab;

    .line 113
    invoke-virtual {v1}, Luab;->b()I

    move-result v3

    add-int/lit8 v3, v3, -0x1

    if-eq v3, v7, :cond_14

    if-eq v3, v5, :cond_12

    iget-object v1, v0, Ltcc;->b:Ljava/lang/Object;

    iget-object v9, v0, Ltcc;->a:Ljava/lang/Object;

    .line 114
    sget-object v0, Ltxx;->a:Ltxx;

    .line 115
    invoke-virtual {v0}, Laaxe;->n()Laawz;

    move-result-object v0

    .line 116
    invoke-virtual {v0}, Laawz;->O()V

    iget-object v3, v0, Laawz;->b:Laaxe;

    .line 117
    check-cast v3, Ltxx;

    move-object v14, v1

    check-cast v14, Ltxf;

    iget-object v15, v14, Ltxf;->a:Ljava/lang/String;

    .line 118
    invoke-static {v15}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    iget v8, v3, Ltxx;->b:I

    or-int/2addr v8, v7

    iput v8, v3, Ltxx;->b:I

    iput-object v15, v3, Ltxx;->c:Ljava/lang/String;

    move-object v3, v9

    check-cast v3, Ltyt;

    iget-object v7, v3, Ltyt;->a:Landroid/content/Context;

    .line 119
    invoke-virtual {v7}, Landroid/content/Context;->getPackageName()Ljava/lang/String;

    move-result-object v7

    .line 120
    invoke-virtual {v0}, Laawz;->O()V

    iget-object v8, v0, Laawz;->b:Laaxe;

    .line 121
    check-cast v8, Ltxx;

    .line 122
    invoke-static {v7}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    iget v10, v8, Ltxx;->b:I

    or-int/2addr v10, v5

    iput v10, v8, Ltxx;->b:I

    iput-object v7, v8, Ltxx;->d:Ljava/lang/String;

    .line 123
    invoke-virtual {v0}, Laawz;->J()Laaxe;

    move-result-object v0

    move-object v10, v0

    check-cast v10, Ltxx;

    iget-object v0, v14, Ltxf;->e:Lwrk;

    .line 124
    invoke-virtual {v0}, Lwrk;->f()Z

    iget-object v7, v3, Ltyt;->f:Lwrk;

    .line 125
    invoke-virtual {v7}, Lwrk;->f()Z

    move-result v8

    if-eqz v8, :cond_11

    .line 126
    invoke-virtual {v7}, Lwrk;->b()Ljava/lang/Object;

    move-result-object v7

    .line 127
    invoke-virtual {v0}, Lwrk;->b()Ljava/lang/Object;

    move-result-object v0

    check-cast v0, Lsqe;

    .line 128
    check-cast v7, Ludo;

    .line 129
    invoke-virtual {v7, v15, v0}, Ludo;->i(Ljava/lang/String;Lsqe;)V

    :try_start_0
    move-object v0, v1

    check-cast v0, Ltxf;

    iget-object v0, v0, Ltxf;->d:Lwrk;

    .line 130
    invoke-virtual {v0}, Lwrk;->f()Z

    .line 131
    invoke-virtual {v0}, Lwrk;->b()Ljava/lang/Object;

    move-result-object v0

    check-cast v0, Laavp;

    .line 132
    invoke-virtual {v0}, Laavp;->j()[B

    move-result-object v0

    sget-object v7, Laawt;->a:Laawt;

    .line 133
    sget-object v8, Ltxs;->a:Ltxs;

    array-length v11, v0

    .line 134
    invoke-static {v8, v0, v6, v11, v7}, Laaxe;->A(Laaxe;[BIILaawt;)Laaxe;

    move-result-object v0

    .line 135
    invoke-static {v0}, Laaxe;->S(Laaxe;)V

    .line 136
    check-cast v0, Ltxs;

    new-instance v11, Lwrt;

    if-eqz v0, :cond_10

    invoke-direct {v11, v0}, Lwrt;-><init>(Ljava/lang/Object;)V
    :try_end_0
    .catch Laaya; {:try_start_0 .. :try_end_0} :catch_0

    iget-object v0, v14, Ltxf;->a:Ljava/lang/String;

    .line 137
    invoke-static {v0}, Ltzv;->a(Ljava/lang/String;)Ltzv;

    move-result-object v0

    new-instance v7, Llai;

    const/4 v8, 0x6

    invoke-direct {v7, v8}, Llai;-><init>(I)V

    new-instance v8, Lycc;

    .line 138
    invoke-direct {v8, v7}, Lycc;-><init>(Ljava/util/concurrent/Callable;)V

    .line 139
    invoke-static {v8}, Luds;->d(Lycb;)Luds;

    move-result-object v7

    move-object v12, v8

    new-instance v8, Llay;

    move-object v13, v12

    const/16 v12, 0xb

    move-object/from16 v16, v13

    const/4 v13, 0x0

    move-object/from16 v20, v16

    invoke-direct/range {v8 .. v13}, Llay;-><init>(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;I[S)V

    iget-object v10, v3, Ltyt;->e:Ljava/util/concurrent/Executor;

    .line 140
    invoke-virtual {v7, v8, v10}, Luds;->g(Lyah;Ljava/util/concurrent/Executor;)Luds;

    move-result-object v7

    new-instance v8, Ltcc;

    invoke-direct {v8, v9, v1, v2, v4}, Ltcc;-><init>(Ljava/lang/Object;Ljava/lang/Object;I[B)V

    .line 141
    invoke-virtual {v7, v8, v10}, Luds;->g(Lyah;Ljava/util/concurrent/Executor;)Luds;

    move-result-object v1

    new-instance v2, Ltyp;

    invoke-direct {v2, v6}, Ltyp;-><init>(I)V

    .line 142
    invoke-virtual {v1, v2, v10}, Luds;->e(Lwqz;Ljava/util/concurrent/Executor;)Luds;

    move-result-object v1

    iget-object v2, v3, Ltyt;->l:Lysr;

    iget-object v7, v0, Ltzv;->a:Ljava/lang/String;

    .line 143
    sget v8, Lucy;->a:I

    new-instance v8, Ltbd;

    invoke-direct {v8, v2, v7, v1, v5}, Ltbd;-><init>(Lysr;Ljava/lang/String;Lycb;I)V

    iget-object v5, v2, Lysr;->b:Ljava/lang/Object;

    check-cast v5, Lucg;

    iget-object v2, v2, Lysr;->a:Ljava/lang/Object;

    .line 144
    invoke-virtual {v5, v8, v2}, Lucg;->b(Lyag;Ljava/util/concurrent/Executor;)Lycb;

    move-result-object v2

    .line 145
    invoke-static {v2}, Luds;->d(Lycb;)Luds;

    move-result-object v2

    new-instance v5, Ltcc;

    const/16 v7, 0xa

    move-object/from16 v12, v20

    invoke-direct {v5, v12, v1, v7, v4}, Ltcc;-><init>(Ljava/lang/Object;Ljava/lang/Object;I[B)V

    .line 146
    invoke-virtual {v2, v5, v10}, Luds;->g(Lyah;Ljava/util/concurrent/Executor;)Luds;

    move-result-object v12

    new-instance v1, Ltcc;

    const/16 v2, 0xb

    invoke-direct {v1, v9, v0, v2}, Ltcc;-><init>(Ljava/lang/Object;Ljava/lang/Object;I)V

    .line 147
    invoke-virtual {v12, v1, v10}, Luds;->g(Lyah;Ljava/util/concurrent/Executor;)Luds;

    move-result-object v1

    move-object v2, v10

    new-instance v10, Ltyf;

    move-object v13, v15

    const/4 v15, 0x0

    move-object v11, v14

    move-object v14, v13

    move-object v13, v11

    move-object v11, v3

    invoke-direct/range {v10 .. v15}, Ltyf;-><init>(Ltyt;Luds;Ltxf;Ljava/lang/String;I)V

    move-object v12, v13

    move-object v13, v14

    .line 148
    invoke-virtual {v1, v10, v2}, Luds;->g(Lyah;Ljava/util/concurrent/Executor;)Luds;

    move-result-object v1

    new-instance v10, Lpka;

    const/4 v15, 0x2

    move-object v14, v0

    .line 149
    invoke-direct/range {v10 .. v15}, Lpka;-><init>(Ltyt;Ltxf;Ljava/lang/String;Ltzv;I)V

    .line 150
    sget v0, Lwnx;->a:I

    .line 151
    invoke-static {}, Lwmz;->b()Lwnp;

    move-result-object v0

    new-instance v3, Lwnw;

    invoke-direct {v3, v0, v10, v6}, Lwnw;-><init>(Lwnp;Lybn;I)V

    new-instance v0, Lybp;

    invoke-direct {v0, v1, v3}, Lybp;-><init>(Lycb;Lybn;)V

    .line 152
    invoke-interface {v1, v0, v2}, Lycb;->b(Ljava/lang/Runnable;Ljava/util/concurrent/Executor;)V

    goto :goto_8

    .line 153
    :cond_10
    :try_start_1
    throw v4
    :try_end_1
    .catch Laaya; {:try_start_1 .. :try_end_1} :catch_0

    :catch_0
    move-exception v0

    .line 154
    new-instance v1, Lyco;

    invoke-direct {v1, v0}, Lyco;-><init>(Ljava/lang/Throwable;)V

    goto :goto_8

    .line 155
    :cond_11
    invoke-static {}, Ltxe;->a()Ltxc;

    move-result-object v0

    sget-object v1, Ltxd;->r:Ltxd;

    iput-object v1, v0, Ltxc;->a:Ltxd;

    const-string v1, "downloadFileGroup: DownloadListener is present but Download Monitor is not provided!"

    iput-object v1, v0, Ltxc;->b:Ljava/lang/String;

    .line 156
    invoke-virtual {v0}, Ltxc;->a()Ltxe;

    move-result-object v0

    .line 157
    new-instance v1, Lyco;

    invoke-direct {v1, v0}, Lyco;-><init>(Ljava/lang/Throwable;)V

    goto :goto_8

    .line 158
    :cond_12
    invoke-virtual {v1}, Luab;->a()Ltwi;

    move-result-object v0

    if-nez v0, :cond_13

    .line 159
    sget-object v0, Lybx;->a:Lycb;

    return-object v0

    .line 160
    :cond_13
    new-instance v1, Lybx;

    invoke-direct {v1, v0}, Lybx;-><init>(Ljava/lang/Object;)V

    :goto_8
    move-object v0, v1

    return-object v0

    .line 161
    :cond_14
    invoke-virtual {v1}, Luab;->c()Lycb;

    move-result-object v0

    return-object v0

    :pswitch_f
    iget-object v1, v0, Ltcc;->a:Ljava/lang/Object;

    move-object v6, v1

    check-cast v6, Ltfz;

    iget-object v2, v6, Ltfz;->g:Ljava/util/Locale;

    .line 162
    move-object/from16 v3, p1

    check-cast v3, Lsse;

    .line 163
    invoke-virtual {v6, v2}, Ltfz;->d(Ljava/util/Locale;)Lycb;

    move-result-object v2

    invoke-static {v2}, Lybv;->v(Lycb;)Lybv;

    move-result-object v7

    move-object v2, v3

    iget-object v3, v0, Ltcc;->b:Ljava/lang/Object;

    new-instance v0, Llay;

    const/16 v4, 0x9

    const/4 v5, 0x0

    invoke-direct/range {v0 .. v5}, Llay;-><init>(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;I[I)V

    iget-object v1, v6, Ltfz;->i:Lycf;

    .line 164
    invoke-virtual {v7, v0, v1}, Lybv;->x(Lyah;Ljava/util/concurrent/Executor;)Lybv;

    move-result-object v0

    return-object v0

    .line 165
    :pswitch_10
    move-object/from16 v1, p1

    check-cast v1, Lj$/util/Optional;

    .line 166
    invoke-virtual {v1}, Lj$/util/Optional;->isEmpty()Z

    move-result v2

    iget-object v3, v0, Ltcc;->b:Ljava/lang/Object;

    if-eqz v2, :cond_15

    sget-object v0, Ltfz;->a:Lxhg;

    invoke-virtual {v0}, Lxgw;->d()Lxhu;

    move-result-object v0

    .line 167
    check-cast v0, Lxhd;

    const/16 v1, 0x24d

    const-string v2, "OrationEventProcessor.java"

    const-string v4, "com/google/android/libraries/inputmethod/voice/smartdictation/service/oration/OrationEventProcessor"

    const-string v5, "onButtonPress"

    invoke-interface {v0, v4, v5, v1, v2}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    move-result-object v0

    check-cast v0, Lxhd;

    new-instance v1, Luuk;

    check-cast v3, Ljava/lang/Enum;

    .line 168
    invoke-direct {v1, v3}, Luuk;-><init>(Ljava/lang/Enum;)V

    const-string v2, "No fulfillment generated for button: %s [SD]"

    .line 169
    invoke-interface {v0, v2, v1}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 170
    sget-object v0, Lybx;->a:Lycb;

    return-object v0

    :cond_15
    iget-object v0, v0, Ltcc;->a:Ljava/lang/Object;

    check-cast v3, Lkxr;

    .line 171
    invoke-virtual {v3}, Lkxr;->a()I

    .line 172
    invoke-virtual {v1}, Lj$/util/Optional;->get()Ljava/lang/Object;

    move-result-object v2

    check-cast v2, Lstd;

    iget-object v2, v2, Lstd;->b:Lssx;

    invoke-virtual {v2}, Ljava/lang/Object;->getClass()Ljava/lang/Class;

    move-result-object v2

    invoke-virtual {v2}, Ljava/lang/Class;->getCanonicalName()Ljava/lang/String;

    .line 173
    invoke-virtual {v1}, Lj$/util/Optional;->get()Ljava/lang/Object;

    move-result-object v2

    check-cast v2, Lstd;

    iget-object v2, v2, Lstd;->a:Ljava/util/List;

    invoke-interface {v2}, Ljava/util/List;->size()I

    .line 174
    invoke-virtual {v1}, Lj$/util/Optional;->get()Ljava/lang/Object;

    move-result-object v2

    check-cast v2, Lstd;

    check-cast v0, Ltfz;

    invoke-virtual {v0}, Ltfz;->c()Lssy;

    move-result-object v3

    iget-object v4, v0, Ltfz;->k:Ltek;

    .line 175
    invoke-interface {v4, v2, v3}, Ltek;->a(Lstd;Lssy;)V

    .line 176
    invoke-virtual {v1}, Lj$/util/Optional;->get()Ljava/lang/Object;

    move-result-object v2

    check-cast v2, Lstd;

    iget-object v2, v2, Lstd;->b:Lssx;

    invoke-interface {v2}, Lssx;->a()I

    move-result v2

    add-int/lit8 v2, v2, -0x1

    if-eqz v2, :cond_16

    if-eq v2, v7, :cond_16

    .line 177
    invoke-virtual {v1}, Lj$/util/Optional;->get()Ljava/lang/Object;

    move-result-object v1

    check-cast v1, Lstd;

    invoke-virtual {v0, v1}, Ltfz;->h(Lstd;)Lycb;

    move-result-object v0

    return-object v0

    :cond_16
    iget-object v2, v0, Ltfz;->w:Lya;

    iget-object v3, v0, Ltfz;->b:Ljava/lang/String;

    iget-object v4, v0, Ltfz;->s:Ltki;

    iget-object v4, v4, Ltki;->a:Lkxw;

    iget v5, v4, Lkxw;->f:I

    invoke-static {v5}, Labkn;->b(I)Labkn;

    move-result-object v5

    if-nez v5, :cond_17

    sget-object v5, Labkn;->a:Labkn;

    .line 178
    :cond_17
    invoke-static {v4}, Lswf;->e(Lkxw;)Lkxw;

    move-result-object v4

    sget-object v6, Lkxw;->a:Lkxw;

    iget-object v7, v0, Ltfz;->s:Ltki;

    move-object/from16 v21, v5

    move-object v5, v4

    move-object/from16 v4, v21

    .line 179
    invoke-virtual/range {v2 .. v7}, Lya;->t(Ljava/lang/String;Labkn;Lkxw;Lkxw;Ltki;)V

    .line 180
    invoke-virtual {v1}, Lj$/util/Optional;->get()Ljava/lang/Object;

    move-result-object v1

    check-cast v1, Lstd;

    invoke-virtual {v0, v1}, Ltfz;->h(Lstd;)Lycb;

    move-result-object v0

    return-object v0

    :pswitch_11
    iget-object v1, v0, Ltcc;->b:Ljava/lang/Object;

    check-cast v1, Ltfz;

    iget-object v1, v1, Ltfz;->y:Lacjv;

    iget-object v2, v1, Lacjv;->a:Ljava/lang/Object;

    check-cast v2, Lsqf;

    iget-object v2, v2, Lsqf;->g:Lssp;

    iput-boolean v7, v2, Lssp;->c:Z

    iget-object v0, v0, Ltcc;->a:Ljava/lang/Object;

    check-cast v0, Ljava/util/Locale;

    .line 181
    invoke-virtual {v1, v0, v7}, Lacjv;->D(Ljava/util/Locale;Z)Lycb;

    move-result-object v0

    goto :goto_9

    .line 182
    :pswitch_12
    move-object/from16 v1, p1

    check-cast v1, Lwyx;

    .line 183
    invoke-virtual {v1}, Lwyx;->isEmpty()Z

    move-result v2

    if-nez v2, :cond_18

    .line 184
    invoke-static {v1}, Lxku;->ai(Ljava/lang/Object;)Lycb;

    move-result-object v0

    goto :goto_9

    :cond_18
    iget-object v1, v0, Ltcc;->b:Ljava/lang/Object;

    iget-object v0, v0, Ltcc;->a:Ljava/lang/Object;

    check-cast v0, Limy;

    iget-object v0, v0, Limy;->a:Ljava/lang/Object;

    move-object v2, v1

    check-cast v2, Ltbx;

    iget-object v2, v2, Ltbx;->a:Ljava/lang/String;

    check-cast v0, Limy;

    .line 185
    invoke-virtual {v0, v2}, Limy;->h(Ljava/lang/String;)Lj$/util/Optional;

    move-result-object v0

    new-instance v2, Lici;

    const/16 v3, 0x9

    invoke-direct {v2, v1, v3}, Lici;-><init>(Ljava/lang/Object;I)V

    .line 186
    invoke-virtual {v0}, Lj$/util/Optional;->isPresent()Z

    move-result v1

    if-ne v7, v1, :cond_19

    invoke-virtual {v0}, Lj$/util/Optional;->get()Ljava/lang/Object;

    move-result-object v0

    iget-object v1, v2, Lici;->a:Ljava/lang/Object;

    .line 187
    check-cast v0, Ltce;

    check-cast v1, Ltbx;

    .line 188
    invoke-interface {v0, v1}, Ltce;->b(Ltbx;)Lycb;

    move-result-object v0

    .line 189
    invoke-static {v0}, Lj$/util/Optional;->ofNullable(Ljava/lang/Object;)Lj$/util/Optional;

    move-result-object v0

    .line 190
    :cond_19
    sget-object v1, Lxed;->a:Lwyx;

    .line 191
    invoke-static {v1}, Lxku;->ai(Ljava/lang/Object;)Lycb;

    move-result-object v1

    invoke-virtual {v0, v1}, Lj$/util/Optional;->orElse(Ljava/lang/Object;)Ljava/lang/Object;

    move-result-object v0

    check-cast v0, Lycb;

    goto :goto_9

    .line 192
    :pswitch_13
    move-object/from16 v1, p1

    check-cast v1, Lwyx;

    .line 193
    invoke-virtual {v1}, Lwyx;->isEmpty()Z

    move-result v2

    if-eqz v2, :cond_1a

    iget-object v1, v0, Ltcc;->b:Ljava/lang/Object;

    iget-object v0, v0, Ltcc;->a:Ljava/lang/Object;

    check-cast v0, Limy;

    iget-object v0, v0, Limy;->a:Ljava/lang/Object;

    check-cast v0, Limy;

    iget-object v0, v0, Limy;->a:Ljava/lang/Object;

    check-cast v0, Ltcg;

    check-cast v1, Ltbx;

    .line 194
    invoke-virtual {v0, v1}, Ltcg;->b(Ltbx;)Lycb;

    move-result-object v0

    goto :goto_9

    .line 195
    :cond_1a
    invoke-static {v1}, Lxku;->ai(Ljava/lang/Object;)Lycb;

    move-result-object v0

    goto :goto_9

    .line 196
    :cond_1b
    sget-object v0, Lybx;->a:Lycb;

    :goto_9
    return-object v0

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
