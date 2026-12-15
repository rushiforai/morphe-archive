.class public final Ltfm;
.super Ljava/lang/Object;
.source "PG"


# static fields
.field public static final a:Lxhg;

.field public static final e:Lswn;


# instance fields
.field public final b:Lqhw;

.field public final c:Lmph;

.field public d:Ltfk;

.field private final f:Lsqc;

.field private final g:Ltfo;

.field private final h:Luci;

.field private final i:Lucg;

.field private final j:Lacjv;


# direct methods
.method static constructor <clinit>()V
    .locals 1

    .line 1
    new-instance v0, Lswn;

    .line 2
    .line 3
    invoke-direct {v0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    sput-object v0, Ltfm;->e:Lswn;

    .line 7
    .line 8
    const-string v0, "com/google/android/libraries/inputmethod/voice/smartdictation/service/oration/AsrSessionManager"

    .line 9
    .line 10
    invoke-static {v0}, Lxhg;->i(Ljava/lang/String;)Lxhg;

    .line 11
    .line 12
    .line 13
    move-result-object v0

    .line 14
    sput-object v0, Ltfm;->a:Lxhg;

    .line 15
    .line 16
    return-void
.end method

.method public constructor <init>(Lucg;Luci;Lsqc;Lqhw;Lmph;Ltfo;Lacjv;)V
    .locals 1

    .line 1
    const-string v0, "asrSessionFactory"

    .line 2
    .line 3
    invoke-static {p1, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    const-string v0, "keyboardStateManager"

    .line 7
    .line 8
    invoke-static {p2, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 9
    .line 10
    .line 11
    const-string v0, "clock"

    .line 12
    .line 13
    invoke-static {p5, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 14
    .line 15
    .line 16
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 17
    .line 18
    .line 19
    iput-object p1, p0, Ltfm;->i:Lucg;

    .line 20
    .line 21
    iput-object p2, p0, Ltfm;->h:Luci;

    .line 22
    .line 23
    iput-object p3, p0, Ltfm;->f:Lsqc;

    .line 24
    .line 25
    iput-object p4, p0, Ltfm;->b:Lqhw;

    .line 26
    .line 27
    iput-object p5, p0, Ltfm;->c:Lmph;

    .line 28
    .line 29
    iput-object p6, p0, Ltfm;->g:Ltfo;

    .line 30
    .line 31
    iput-object p7, p0, Ltfm;->j:Lacjv;

    .line 32
    .line 33
    return-void
.end method


# virtual methods
.method public final declared-synchronized a(ZZLjava/util/Locale;Lspw;Lacsc;Lkyd;)Lycb;
    .locals 24

    move-object/from16 v1, p0

    move-object/from16 v0, p4

    monitor-enter p0

    :try_start_0
    const-string v2, "newOrationEventProcessor"

    invoke-static {v0, v2}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    const-string v2, "orationRequests"

    move-object/from16 v8, p5

    invoke-static {v8, v2}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 1
    iget-object v2, v1, Ltfm;->d:Ltfk;

    if-eqz v2, :cond_0

    if-nez p1, :cond_0

    const/4 v4, 0x1

    move/from16 v21, v4

    goto :goto_0

    :cond_0
    const/16 v21, 0x0

    :goto_0
    if-eqz v21, :cond_1

    iget-object v4, v1, Ltfm;->c:Lmph;

    invoke-interface {v4}, Lmph;->a()J

    move-result-wide v4

    goto :goto_1

    :cond_1
    const-wide/16 v4, 0x0

    :goto_1
    if-eqz p1, :cond_3

    if-eqz v2, :cond_3

    iget-object v6, v2, Ltfk;->n:Ljava/util/concurrent/atomic/AtomicBoolean;

    .line 2
    invoke-virtual {v6}, Ljava/util/concurrent/atomic/AtomicBoolean;->get()Z

    move-result v6

    if-nez v6, :cond_3

    sget-object v3, Ltfm;->a:Lxhg;

    invoke-virtual {v3}, Lxgw;->b()Lxhu;

    move-result-object v3

    const-string v6, "com/google/android/libraries/inputmethod/voice/smartdictation/service/oration/AsrSessionManager"

    const-string v7, "resetAndStart"

    const-string v8, "AsrSessionManager.kt"

    const/16 v9, 0x3d

    .line 3
    invoke-interface {v3, v6, v7, v9, v8}, Lxhu;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    move-result-object v3

    check-cast v3, Lxhd;

    iget-object v6, v2, Ltfk;->q:Ljava/lang/String;

    .line 4
    invoke-interface {v0}, Lspw;->a()Ljava/lang/String;

    move-result-object v7

    const-string v8, "#reset keeping alive asrSession:%s for new oration:%s [SD]"

    .line 5
    invoke-interface {v3, v8, v6, v7}, Lxhd;->I(Ljava/lang/String;Ljava/lang/Object;Ljava/lang/Object;)V

    if-eqz p2, :cond_2

    new-instance v3, Lnsz;

    const/4 v6, 0x5

    const/4 v7, 0x0

    invoke-direct {v3, v2, v0, v6, v7}, Lnsz;-><init>(Ljava/lang/Object;Ljava/lang/Object;I[B)V

    iget-object v0, v2, Ltfk;->p:Ljava/util/concurrent/Executor;

    .line 6
    invoke-static {v3, v0}, Lxku;->an(Lyag;Ljava/util/concurrent/Executor;)Lycb;

    move-result-object v0

    goto :goto_2

    .line 7
    :cond_2
    iget-object v2, v1, Ltfm;->f:Lsqc;

    .line 8
    invoke-virtual {v2, v0}, Lsqc;->k(Lspw;)V

    .line 9
    invoke-virtual {v2}, Lsqc;->j()V

    .line 10
    sget-object v0, Lybx;->a:Lycb;

    :goto_2
    move-wide/from16 v22, v4

    goto/16 :goto_3

    :cond_3
    iget-object v9, v1, Ltfm;->f:Lsqc;

    .line 11
    invoke-virtual {v9, v0}, Lsqc;->k(Lspw;)V

    .line 12
    invoke-virtual {v9}, Lsqc;->i()V

    sget-object v2, Lspt;->a:Lspt;

    .line 13
    invoke-virtual {v1, v2}, Ltfm;->b(Lspt;)V

    iget-object v2, v1, Ltfm;->i:Lucg;

    move-wide v5, v4

    iget-object v4, v1, Ltfm;->g:Ltfo;

    iget-object v7, v1, Ltfm;->h:Luci;

    .line 14
    invoke-virtual {v7}, Luci;->n()Lszc;

    move-result-object v7

    iget-object v7, v7, Lszc;->c:Lesx;

    move-wide v10, v5

    move-object v5, v7

    iget-object v7, v1, Ltfm;->j:Lacjv;

    iget-object v2, v2, Lucg;->a:Ljava/lang/Object;

    move-object v6, v2

    check-cast v6, Lucv;

    iget-object v6, v6, Lucv;->h:Ljava/lang/Object;

    move-object v12, v2

    check-cast v12, Lucv;

    iget-object v12, v12, Lucv;->f:Ljava/lang/Object;

    move-object v13, v2

    check-cast v13, Lucv;

    iget-object v13, v13, Lucv;->i:Ljava/lang/Object;

    move-object v14, v2

    check-cast v14, Lucv;

    iget-object v14, v14, Lucv;->e:Ljava/lang/Object;

    check-cast v6, Lsno;

    .line 15
    invoke-virtual {v6}, Lsno;->a()Ltfe;

    move-result-object v6

    check-cast v12, Lsno;

    .line 16
    invoke-virtual {v12}, Lsno;->a()Ltfe;

    move-result-object v12

    .line 17
    invoke-interface {v13}, Labug;->get()Ljava/lang/Object;

    move-result-object v13

    invoke-interface {v14}, Labug;->get()Ljava/lang/Object;

    move-result-object v14

    check-cast v14, Llhc;

    move-object v15, v2

    check-cast v15, Lucv;

    iget-object v15, v15, Lucv;->b:Ljava/lang/Object;

    invoke-interface {v15}, Labug;->get()Ljava/lang/Object;

    move-result-object v15

    check-cast v15, Ltea;

    move-object v3, v2

    check-cast v3, Lucv;

    iget-object v3, v3, Lucv;->a:Ljava/lang/Object;

    move-object/from16 v17, v13

    move-object v13, v14

    move-object v14, v15

    .line 18
    invoke-static {}, Lnqj;->c()Lycf;

    move-result-object v15

    .line 19
    invoke-interface {v3}, Labug;->get()Ljava/lang/Object;

    move-result-object v3

    check-cast v3, Lmph;

    move-object/from16 v18, v2

    move-object/from16 v2, v18

    check-cast v2, Lucv;

    iget-object v2, v2, Lucv;->c:Ljava/lang/Object;

    move-object/from16 v19, v17

    .line 20
    invoke-static {}, Lppx;->a()Lqhw;

    move-result-object v17

    .line 21
    invoke-interface {v2}, Labug;->get()Ljava/lang/Object;

    move-result-object v2

    check-cast v2, Ltad;

    move-object/from16 p1, v2

    move-object/from16 v2, v18

    check-cast v2, Lucv;

    iget-object v2, v2, Lucv;->g:Ljava/lang/Object;

    invoke-interface {v2}, Labug;->get()Ljava/lang/Object;

    move-result-object v2

    check-cast v2, Ltjc;

    move-object/from16 p2, v2

    move-object/from16 v2, v18

    check-cast v2, Lucv;

    iget-object v2, v2, Lucv;->d:Ljava/lang/Object;

    check-cast v2, Ltjj;

    .line 22
    invoke-virtual {v2}, Ltjj;->a()Lvon;

    move-result-object v20

    move-object/from16 v16, v3

    const/4 v2, 0x0

    new-instance v3, Ltfk;

    .line 23
    move-object/from16 v18, v19

    check-cast v18, Lswn;

    move-object/from16 v18, p1

    move-object/from16 v19, p2

    move-wide/from16 v22, v10

    move-object/from16 v10, p6

    move-object v11, v6

    move-object/from16 v6, p3

    invoke-direct/range {v3 .. v20}, Ltfk;-><init>(Ltfo;Lesx;Ljava/util/Locale;Lacjv;Lacsc;Lspw;Lkyd;Ltfe;Ltfe;Llhc;Ltea;Ljava/util/concurrent/ScheduledExecutorService;Lmph;Lqhw;Ltad;Ltjc;Lvon;)V

    iput-object v3, v1, Ltfm;->d:Ltfk;

    sget-object v4, Ltfm;->a:Lxhg;

    invoke-virtual {v4}, Lxgw;->b()Lxhu;

    move-result-object v4

    const-string v5, "com/google/android/libraries/inputmethod/voice/smartdictation/service/oration/AsrSessionManager"

    const-string v6, "createNewAsrSession"

    const-string v7, "AsrSessionManager.kt"

    const/16 v8, 0x7f

    .line 24
    invoke-interface {v4, v5, v6, v8, v7}, Lxhu;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    move-result-object v4

    check-cast v4, Lxhd;

    new-instance v5, Ltfl;

    invoke-direct {v5, v3, v2}, Ltfl;-><init>(Ljava/lang/Object;I)V

    new-instance v2, Lacto;

    invoke-direct {v2, v5}, Lacto;-><init>(Lacxh;)V

    const-string v5, "#reset Set %s on %s [SD]"

    .line 25
    invoke-interface {v4, v5, v2, v0}, Lxhd;->I(Ljava/lang/String;Ljava/lang/Object;Ljava/lang/Object;)V

    new-instance v0, Lgqq;

    const/16 v2, 0x9

    invoke-direct {v0, v3, v2}, Lgqq;-><init>(Ljava/lang/Object;I)V

    iget-object v2, v3, Ltfk;->p:Ljava/util/concurrent/Executor;

    .line 26
    invoke-static {v0, v2}, Lxku;->an(Lyag;Ljava/util/concurrent/Executor;)Lycb;

    move-result-object v0

    :goto_3
    if-eqz v21, :cond_4

    .line 27
    new-instance v2, Lsjh;

    const/4 v3, 0x2

    move-wide/from16 v10, v22

    invoke-direct {v2, v1, v10, v11, v3}, Lsjh;-><init>(Ltfm;JI)V

    sget-object v3, Lyav;->a:Lyav;

    .line 28
    invoke-static {v0, v2, v3}, Lxku;->au(Lycb;Lybn;Ljava/util/concurrent/Executor;)V
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    :cond_4
    monitor-exit p0

    return-object v0

    :goto_4
    :try_start_1
    monitor-exit p0
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    throw v0

    :catchall_0
    move-exception v0

    goto :goto_4
.end method

.method public final b(Lspt;)V
    .locals 5

    .line 1
    sget-object v0, Ltfm;->a:Lxhg;

    .line 2
    .line 3
    invoke-virtual {v0}, Lxgw;->b()Lxhu;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    const/16 v1, 0x8b

    .line 8
    .line 9
    const-string v2, "AsrSessionManager.kt"

    .line 10
    .line 11
    const-string v3, "com/google/android/libraries/inputmethod/voice/smartdictation/service/oration/AsrSessionManager"

    .line 12
    .line 13
    const-string v4, "stop"

    .line 14
    .line 15
    invoke-interface {v0, v3, v4, v1, v2}, Lxhu;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 16
    .line 17
    .line 18
    move-result-object v0

    .line 19
    check-cast v0, Lxhd;

    .line 20
    .line 21
    iget-object v1, p0, Ltfm;->d:Ltfk;

    .line 22
    .line 23
    if-eqz v1, :cond_0

    .line 24
    .line 25
    iget-object v1, v1, Ltfk;->q:Ljava/lang/String;

    .line 26
    .line 27
    goto :goto_0

    .line 28
    :cond_0
    const/4 v1, 0x0

    .line 29
    :goto_0
    const-string v2, "#stop stopping asrSession:%s reason:%s [SD]"

    .line 30
    .line 31
    invoke-interface {v0, v2, v1, p1}, Lxhd;->I(Ljava/lang/String;Ljava/lang/Object;Ljava/lang/Object;)V

    .line 32
    .line 33
    .line 34
    iget-object p0, p0, Ltfm;->d:Ltfk;

    .line 35
    .line 36
    if-eqz p0, :cond_1

    .line 37
    .line 38
    invoke-virtual {p0, p1}, Ltfk;->b(Lspt;)V

    .line 39
    .line 40
    .line 41
    :cond_1
    return-void
.end method
