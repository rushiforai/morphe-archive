.class public final Liqf;
.super Ljava/lang/Object;
.source "PG"


# static fields
.field public static final a:Lxhg;


# instance fields
.field public final A:Lrfe;

.field public B:Labat;

.field public final C:Lity;

.field public final D:Loki;

.field public final E:Lljj;

.field public F:Lvon;

.field public final G:Llut;

.field private final H:Lactd;

.field private final I:Ljcv;

.field public final b:Lirw;

.field public final c:Lisk;

.field public final d:Liqo;

.field public final e:Liqm;

.field public final f:Landroid/content/Context;

.field public final g:Lipq;

.field public final h:Litc;

.field public i:Lisn;

.field public final j:Ltjc;

.field public final k:Liql;

.field public l:Lpho;

.field public m:Landroid/view/inputmethod/EditorInfo;

.field public n:Z

.field public o:Ljava/lang/String;

.field public final p:Lqpl;

.field public final q:Lqpl;

.field public final r:Liqe;

.field public final s:Lrjg;

.field public final t:Lpgl;

.field public final u:Lsgq;

.field public final v:Lpmi;

.field public final w:Liqj;

.field public x:Z

.field public final y:Ltlm;

.field public final z:Lqhw;


# direct methods
.method static constructor <clinit>()V
    .locals 1

    .line 1
    const-string v0, "com/google/android/apps/inputmethod/libs/nga/impl/NgaExtension"

    .line 2
    .line 3
    invoke-static {v0}, Lxhg;->i(Ljava/lang/String;)Lxhg;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    sput-object v0, Liqf;->a:Lxhg;

    .line 8
    .line 9
    return-void
.end method

.method public constructor <init>(Landroid/content/Context;Lqhw;Loki;Llut;Liqo;Lirw;Litc;Ljcv;Lactd;Ltjc;Lljj;)V
    .locals 11

    move-object/from16 v0, p5

    move-object/from16 v4, p7

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    new-instance v1, Lizi;

    const/4 v2, 0x1

    invoke-direct {v1, p0, v2}, Lizi;-><init>(Ljava/lang/Object;I)V

    iput-object v1, p0, Liqf;->p:Lqpl;

    new-instance v1, Lipz;

    invoke-direct {v1, p0}, Lipz;-><init>(Liqf;)V

    iput-object v1, p0, Liqf;->s:Lrjg;

    new-instance v1, Liqa;

    .line 2
    invoke-direct {v1, p0}, Liqa;-><init>(Liqf;)V

    iput-object v1, p0, Liqf;->t:Lpgl;

    new-instance v1, Liqb;

    .line 3
    invoke-direct {v1, p0}, Liqb;-><init>(Liqf;)V

    iput-object v1, p0, Liqf;->u:Lsgq;

    new-instance v1, Liqc;

    .line 4
    invoke-direct {v1, p0}, Liqc;-><init>(Liqf;)V

    iput-object v1, p0, Liqf;->v:Lpmi;

    const/4 v1, 0x0

    iput-boolean v1, p0, Liqf;->x:Z

    .line 5
    sget-object v3, Lsms;->k:Lomh;

    .line 6
    sget-object v5, Lrfk;->a:Lrfk;

    new-instance v6, Lrfe;

    new-instance v7, Lwrt;

    .line 7
    invoke-virtual {v3}, Ljava/lang/Object;->getClass()Ljava/lang/Class;

    invoke-direct {v7, v3}, Lwrt;-><init>(Ljava/lang/Object;)V

    const/4 v3, 0x3

    .line 8
    invoke-direct {v6, v7, v5, v3}, Lrfh;-><init>(Lwrk;Lrfk;I)V

    .line 9
    invoke-virtual {v6}, Lrfh;->j()V

    iput-object v6, p0, Liqf;->A:Lrfe;

    const/4 v3, 0x0

    iput-object v3, p0, Liqf;->B:Labat;

    iput-object p1, p0, Liqf;->f:Landroid/content/Context;

    iput-object p2, p0, Liqf;->z:Lqhw;

    iput-object p3, p0, Liqf;->D:Loki;

    iput-object v4, p0, Liqf;->h:Litc;

    .line 10
    new-instance v3, Lipq;

    invoke-direct {v3}, Ljava/lang/Object;-><init>()V

    iput-object v3, p0, Liqf;->g:Lipq;

    iput-object p4, p0, Liqf;->G:Llut;

    move-object/from16 v3, p8

    iput-object v3, p0, Liqf;->I:Ljcv;

    iput-object v0, p0, Liqf;->d:Liqo;

    .line 11
    new-instance v3, Lisk;

    invoke-static {v0}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    new-instance v5, Lkrq;

    invoke-direct {v5, v0, v2}, Lkrq;-><init>(Ljava/lang/Object;I)V

    invoke-direct {v3, p2, v5}, Lisk;-><init>(Lqhw;Lwsj;)V

    iput-object v3, p0, Liqf;->c:Lisk;

    move-object/from16 p2, p6

    iput-object p2, p0, Liqf;->b:Lirw;

    new-instance v3, Liqm;

    new-instance v5, Lgjt;

    const/4 v6, 0x6

    .line 12
    invoke-direct {v5, p0, v6}, Lgjt;-><init>(Ljava/lang/Object;I)V

    .line 13
    invoke-static {v0}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    new-instance v6, Lipx;

    invoke-direct {v6, v0, v1}, Lipx;-><init>(Ljava/lang/Object;I)V

    invoke-direct {v3, v5, v6}, Liqm;-><init>(Ljava/lang/Runnable;Ljava/util/function/Supplier;)V

    iput-object v3, p0, Liqf;->e:Liqm;

    new-instance v7, Lkpa;

    .line 14
    invoke-static {}, Lnqa;->a()Lnqa;

    move-result-object v1

    iget-object v1, v1, Lnqa;->b:Lycf;

    invoke-direct {v7, p1, v1}, Lkpa;-><init>(Landroid/content/Context;Ljava/util/concurrent/Executor;)V

    new-instance v5, Lity;

    move-object v8, p0

    move-object v6, p1

    move-object v9, p4

    move-object v10, v7

    move-object v7, p3

    .line 15
    invoke-direct/range {v5 .. v10}, Lity;-><init>(Landroid/content/Context;Loki;Liqf;Llut;Lkpa;)V

    move-object v7, v10

    iput-object v5, p0, Liqf;->C:Lity;

    new-instance v1, Liql;

    .line 16
    invoke-static {v0}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    new-instance v6, Lkrq;

    invoke-direct {v6, v0, v2}, Lkrq;-><init>(Ljava/lang/Object;I)V

    move-object v8, p2

    move-object v0, v1

    move-object v2, v6

    move-object v1, p3

    move-object v6, v5

    move-object v5, v3

    move-object v3, p4

    invoke-direct/range {v0 .. v8}, Liql;-><init>(Loki;Lwsj;Llut;Litc;Liqm;Lity;Lkpa;Lirw;)V

    move-object v5, v6

    iput-object v0, p0, Liqf;->k:Liql;

    move-object/from16 p2, p9

    iput-object p2, p0, Liqf;->H:Lactd;

    move-object/from16 p2, p10

    iput-object p2, p0, Liqf;->j:Ltjc;

    new-instance p2, Liqd;

    .line 17
    invoke-direct {p2, p0}, Liqd;-><init>(Liqf;)V

    iput-object p2, p0, Liqf;->q:Lqpl;

    new-instance p2, Liqe;

    invoke-direct {p2}, Ljava/lang/Object;-><init>()V

    iput-object p2, p0, Liqf;->r:Liqe;

    new-instance p2, Liqj;

    .line 18
    invoke-direct {p2, v4, v5}, Liqj;-><init>(Litc;Lity;)V

    iput-object p2, p0, Liqf;->w:Liqj;

    .line 19
    new-instance p2, Ltlm;

    invoke-static {p3}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    new-instance v0, Lipy;

    invoke-direct {v0, p3}, Lipy;-><init>(Loki;)V

    invoke-direct {p2, v0}, Ltlm;-><init>(Ltlk;)V

    iput-object p2, p0, Liqf;->y:Ltlm;

    move-object/from16 p2, p11

    iput-object p2, p0, Liqf;->E:Lljj;

    return-void
.end method


# virtual methods
.method public final a()Lcom/google/android/apps/inputmethod/libs/nga/impl/input/NgaInputManager;
    .locals 0

    .line 1
    iget-object p0, p0, Liqf;->k:Liql;

    .line 2
    .line 3
    iget-object p0, p0, Liql;->c:Lirj;

    .line 4
    .line 5
    if-nez p0, :cond_0

    .line 6
    .line 7
    const/4 p0, 0x0

    .line 8
    goto :goto_0

    .line 9
    :cond_0
    iget-object p0, p0, Lirj;->h:Lcom/google/android/apps/inputmethod/libs/nga/impl/input/NgaInputManager;

    .line 10
    .line 11
    :goto_0
    return-object p0
.end method

.method public final b()Lisn;
    .locals 1

    .line 1
    iget-object v0, p0, Liqf;->i:Lisn;

    .line 2
    .line 3
    if-nez v0, :cond_0

    .line 4
    .line 5
    iget-object v0, p0, Liqf;->H:Lactd;

    .line 6
    .line 7
    check-cast v0, Litk;

    .line 8
    .line 9
    invoke-virtual {v0}, Litk;->a()Litj;

    .line 10
    .line 11
    .line 12
    move-result-object v0

    .line 13
    iput-object v0, p0, Liqf;->i:Lisn;

    .line 14
    .line 15
    :cond_0
    return-object v0
.end method

.method public final c(Ljava/lang/String;)V
    .locals 2

    .line 1
    sget-object v0, Lkxe;->a:Lkxe;

    .line 2
    .line 3
    sget-object v1, Labat;->a:Labat;

    .line 4
    .line 5
    invoke-virtual {p0, p1, v0, v1}, Liqf;->d(Ljava/lang/String;Lkxe;Labat;)V

    .line 6
    .line 7
    .line 8
    return-void
.end method

.method public final d(Ljava/lang/String;Lkxe;Labat;)V
    .locals 5

    .line 1
    sget-object v0, Liqf;->a:Lxhg;

    .line 2
    .line 3
    invoke-virtual {v0}, Lxgw;->d()Lxhu;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    check-cast v0, Lxhd;

    .line 8
    .line 9
    const/16 v1, 0x366

    .line 10
    .line 11
    const-string v2, "NgaExtension.java"

    .line 12
    .line 13
    const-string v3, "com/google/android/apps/inputmethod/libs/nga/impl/NgaExtension"

    .line 14
    .line 15
    const-string v4, "handleFallbackFailure"

    .line 16
    .line 17
    invoke-interface {v0, v3, v4, v1, v2}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 18
    .line 19
    .line 20
    move-result-object v0

    .line 21
    check-cast v0, Lxhd;

    .line 22
    .line 23
    invoke-virtual {p2}, Lkxe;->a()I

    .line 24
    .line 25
    .line 26
    move-result v1

    .line 27
    invoke-static {v1}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 28
    .line 29
    .line 30
    move-result-object v1

    .line 31
    invoke-virtual {p3}, Labat;->a()I

    .line 32
    .line 33
    .line 34
    move-result v2

    .line 35
    invoke-static {v2}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 36
    .line 37
    .line 38
    move-result-object v2

    .line 39
    const-string v3, "%s failedProvider=%d dictationStatus=%d [SDG]"

    .line 40
    .line 41
    invoke-interface {v0, v3, p1, v1, v2}, Lxhd;->O(Ljava/lang/String;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;)V

    .line 42
    .line 43
    .line 44
    sget-object p1, Lkxe;->e:Lkxe;

    .line 45
    .line 46
    const v0, 0x7f1416bf

    .line 47
    .line 48
    .line 49
    if-ne p2, p1, :cond_0

    .line 50
    .line 51
    sget-object p1, Labat;->B:Labat;

    .line 52
    .line 53
    if-ne p3, p1, :cond_0

    .line 54
    .line 55
    const v0, 0x7f140b08

    .line 56
    .line 57
    .line 58
    :cond_0
    iget-object p1, p0, Liqf;->D:Loki;

    .line 59
    .line 60
    invoke-virtual {p1}, Loki;->j()Landroid/content/Context;

    .line 61
    .line 62
    .line 63
    move-result-object p1

    .line 64
    if-nez p1, :cond_1

    .line 65
    .line 66
    iget-object p1, p0, Liqf;->f:Landroid/content/Context;

    .line 67
    .line 68
    :cond_1
    const/4 p2, 0x1

    .line 69
    const/4 p3, 0x0

    .line 70
    new-array v1, p3, [Ljava/lang/Object;

    .line 71
    .line 72
    invoke-static {p1, p2, v0, v1}, Lnrp;->ai(Landroid/content/Context;II[Ljava/lang/Object;)V

    .line 73
    .line 74
    .line 75
    iget-object p1, p0, Liqf;->z:Lqhw;

    .line 76
    .line 77
    sget-object p2, Lsni;->i:Lsni;

    .line 78
    .line 79
    new-array v0, p3, [Ljava/lang/Object;

    .line 80
    .line 81
    invoke-interface {p1, p2, v0}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 82
    .line 83
    .line 84
    invoke-virtual {p0}, Liqf;->k()V

    .line 85
    .line 86
    .line 87
    iget-object p1, p0, Liqf;->h:Litc;

    .line 88
    .line 89
    invoke-interface {p1}, Litc;->a()V

    .line 90
    .line 91
    .line 92
    sget-object p2, Lsnk;->Q:Lomh;

    .line 93
    .line 94
    invoke-interface {p2}, Lomh;->g()Ljava/lang/Object;

    .line 95
    .line 96
    .line 97
    move-result-object p2

    .line 98
    check-cast p2, Ljava/lang/Boolean;

    .line 99
    .line 100
    invoke-virtual {p2}, Ljava/lang/Boolean;->booleanValue()Z

    .line 101
    .line 102
    .line 103
    move-result p2

    .line 104
    if-eqz p2, :cond_3

    .line 105
    .line 106
    iget-object p2, p0, Liqf;->d:Liqo;

    .line 107
    .line 108
    iput-boolean p3, p2, Liqo;->o:Z

    .line 109
    .line 110
    invoke-virtual {p2}, Liqo;->b()V

    .line 111
    .line 112
    .line 113
    invoke-virtual {p2}, Liqo;->d()Z

    .line 114
    .line 115
    .line 116
    move-result p3

    .line 117
    if-eqz p3, :cond_2

    .line 118
    .line 119
    invoke-virtual {p0}, Liqf;->e()V

    .line 120
    .line 121
    .line 122
    :cond_2
    invoke-virtual {p0}, Liqf;->m()Z

    .line 123
    .line 124
    .line 125
    iget-object p0, p2, Liqo;->l:Lipm;

    .line 126
    .line 127
    iget-boolean p0, p0, Lipm;->c:Z

    .line 128
    .line 129
    if-eqz p0, :cond_3

    .line 130
    .line 131
    invoke-interface {p1}, Litc;->f()V

    .line 132
    .line 133
    .line 134
    :cond_3
    return-void
.end method

.method public final e()V
    .locals 21

    .line 1
    move-object/from16 v0, p0

    .line 2
    .line 3
    iget-object v1, v0, Liqf;->d:Liqo;

    .line 4
    .line 5
    iget-object v2, v1, Liqo;->m:Lipm;

    .line 6
    .line 7
    iget-object v2, v1, Liqo;->l:Lipm;

    .line 8
    .line 9
    iget-object v2, v1, Liqo;->l:Lipm;

    .line 10
    .line 11
    invoke-virtual {v2}, Lipm;->b()Z

    .line 12
    .line 13
    .line 14
    move-result v2

    .line 15
    if-eqz v2, :cond_0

    .line 16
    .line 17
    iget-object v2, v0, Liqf;->k:Liql;

    .line 18
    .line 19
    iget-object v2, v2, Liql;->b:Liqp;

    .line 20
    .line 21
    if-eqz v2, :cond_0

    .line 22
    .line 23
    sget-object v3, Liql;->a:Lxhg;

    .line 24
    .line 25
    invoke-virtual {v3}, Lxgw;->b()Lxhu;

    .line 26
    .line 27
    .line 28
    move-result-object v3

    .line 29
    check-cast v3, Lxhd;

    .line 30
    .line 31
    const/16 v4, 0x8e

    .line 32
    .line 33
    const-string v5, "NgaInputHandlerFactory.java"

    .line 34
    .line 35
    const-string v6, "com/google/android/apps/inputmethod/libs/nga/impl/NgaInputHandlerFactory"

    .line 36
    .line 37
    const-string v7, "restorePrimary"

    .line 38
    .line 39
    invoke-interface {v3, v6, v7, v4, v5}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 40
    .line 41
    .line 42
    move-result-object v3

    .line 43
    check-cast v3, Lxhd;

    .line 44
    .line 45
    const-string v4, "restoring primary [SDG]"

    .line 46
    .line 47
    invoke-interface {v3, v4}, Lxhd;->t(Ljava/lang/String;)V

    .line 48
    .line 49
    .line 50
    invoke-virtual {v2}, Liqp;->k()V

    .line 51
    .line 52
    .line 53
    :cond_0
    iget-object v2, v0, Liqf;->e:Liqm;

    .line 54
    .line 55
    iget-boolean v3, v2, Liqm;->c:Z

    .line 56
    .line 57
    const/4 v4, 0x0

    .line 58
    const/4 v5, 0x1

    .line 59
    if-eqz v3, :cond_3

    .line 60
    .line 61
    iget-object v3, v1, Liqo;->l:Lipm;

    .line 62
    .line 63
    invoke-virtual {v3}, Lipm;->b()Z

    .line 64
    .line 65
    .line 66
    move-result v3

    .line 67
    if-nez v3, :cond_1

    .line 68
    .line 69
    iget-object v3, v1, Liqo;->l:Lipm;

    .line 70
    .line 71
    invoke-virtual {v3}, Lipm;->c()Z

    .line 72
    .line 73
    .line 74
    move-result v3

    .line 75
    if-eqz v3, :cond_3

    .line 76
    .line 77
    :cond_1
    invoke-virtual {v2}, Liqm;->b()V

    .line 78
    .line 79
    .line 80
    iput-boolean v5, v1, Liqo;->n:Z

    .line 81
    .line 82
    iget-object v2, v0, Liqf;->D:Loki;

    .line 83
    .line 84
    new-instance v3, Lqey;

    .line 85
    .line 86
    iget-object v6, v1, Liqo;->l:Lipm;

    .line 87
    .line 88
    invoke-virtual {v6}, Lipm;->c()Z

    .line 89
    .line 90
    .line 91
    move-result v6

    .line 92
    if-eq v5, v6, :cond_2

    .line 93
    .line 94
    move-object v6, v4

    .line 95
    goto :goto_0

    .line 96
    :cond_2
    const-string v6, "auto start voice"

    .line 97
    .line 98
    :goto_0
    const/16 v7, -0x273a

    .line 99
    .line 100
    const v8, 0x7fffffff

    .line 101
    .line 102
    .line 103
    invoke-direct {v3, v7, v4, v6, v8}, Lqey;-><init>(ILqex;Ljava/lang/Object;I)V

    .line 104
    .line 105
    .line 106
    new-instance v6, Lojj;

    .line 107
    .line 108
    invoke-direct {v6}, Lojj;-><init>()V

    .line 109
    .line 110
    .line 111
    sget-object v7, Lqdz;->a:Lqdz;

    .line 112
    .line 113
    iput-object v7, v6, Lojj;->a:Lqdz;

    .line 114
    .line 115
    invoke-virtual {v6}, Lojj;->r()V

    .line 116
    .line 117
    .line 118
    invoke-virtual {v6, v3}, Lojj;->o(Lqey;)V

    .line 119
    .line 120
    .line 121
    invoke-virtual {v2, v6}, Loki;->O(Lojj;)V

    .line 122
    .line 123
    .line 124
    :cond_3
    iget-object v2, v0, Liqf;->C:Lity;

    .line 125
    .line 126
    invoke-virtual {v0}, Liqf;->a()Lcom/google/android/apps/inputmethod/libs/nga/impl/input/NgaInputManager;

    .line 127
    .line 128
    .line 129
    move-result-object v3

    .line 130
    iget-object v6, v1, Liqo;->l:Lipm;

    .line 131
    .line 132
    iget-object v7, v1, Liqo;->m:Lipm;

    .line 133
    .line 134
    iput-object v6, v2, Lity;->d:Lipm;

    .line 135
    .line 136
    sget-object v8, Lsnk;->Q:Lomh;

    .line 137
    .line 138
    invoke-interface {v8}, Lomh;->g()Ljava/lang/Object;

    .line 139
    .line 140
    .line 141
    move-result-object v9

    .line 142
    check-cast v9, Ljava/lang/Boolean;

    .line 143
    .line 144
    invoke-virtual {v9}, Ljava/lang/Boolean;->booleanValue()Z

    .line 145
    .line 146
    .line 147
    move-result v9

    .line 148
    const/4 v10, 0x0

    .line 149
    if-eqz v9, :cond_4

    .line 150
    .line 151
    iget-object v9, v2, Lity;->d:Lipm;

    .line 152
    .line 153
    iget-object v9, v9, Lipm;->j:Lkyd;

    .line 154
    .line 155
    sget-object v11, Lkyd;->c:Lkyd;

    .line 156
    .line 157
    if-ne v9, v11, :cond_4

    .line 158
    .line 159
    move v9, v5

    .line 160
    goto :goto_1

    .line 161
    :cond_4
    move v9, v10

    .line 162
    :goto_1
    iput-boolean v9, v2, Lity;->e:Z

    .line 163
    .line 164
    iget-object v9, v2, Lity;->h:Loki;

    .line 165
    .line 166
    if-eqz v9, :cond_5

    .line 167
    .line 168
    invoke-virtual {v9}, Loki;->B()Lqge;

    .line 169
    .line 170
    .line 171
    move-result-object v9

    .line 172
    if-eqz v9, :cond_5

    .line 173
    .line 174
    iget-object v9, v2, Lity;->i:Llut;

    .line 175
    .line 176
    invoke-virtual {v9}, Llut;->H()Z

    .line 177
    .line 178
    .line 179
    move-result v9

    .line 180
    if-eqz v9, :cond_5

    .line 181
    .line 182
    iget-boolean v9, v6, Lipm;->c:Z

    .line 183
    .line 184
    if-eqz v9, :cond_5

    .line 185
    .line 186
    invoke-virtual {v6}, Lipm;->c()Z

    .line 187
    .line 188
    .line 189
    move-result v9

    .line 190
    if-nez v9, :cond_5

    .line 191
    .line 192
    iget-boolean v9, v6, Lipm;->b:Z

    .line 193
    .line 194
    if-eqz v9, :cond_5

    .line 195
    .line 196
    iget-boolean v9, v6, Lipm;->d:Z

    .line 197
    .line 198
    if-eqz v9, :cond_6

    .line 199
    .line 200
    iget-object v9, v2, Lity;->a:Lkny;

    .line 201
    .line 202
    invoke-virtual {v9, v5}, Lkny;->k(Z)V

    .line 203
    .line 204
    .line 205
    goto :goto_2

    .line 206
    :cond_5
    iget-object v9, v2, Lity;->a:Lkny;

    .line 207
    .line 208
    invoke-virtual {v9, v10}, Lkny;->k(Z)V

    .line 209
    .line 210
    .line 211
    :cond_6
    :goto_2
    invoke-virtual {v6}, Lipm;->a()Z

    .line 212
    .line 213
    .line 214
    move-result v9

    .line 215
    if-nez v9, :cond_7

    .line 216
    .line 217
    invoke-virtual {v2}, Lity;->d()V

    .line 218
    .line 219
    .line 220
    :cond_7
    invoke-virtual {v6}, Lipm;->d()Z

    .line 221
    .line 222
    .line 223
    move-result v9

    .line 224
    const/4 v11, 0x2

    .line 225
    if-nez v9, :cond_b

    .line 226
    .line 227
    invoke-virtual {v7}, Lipm;->d()Z

    .line 228
    .line 229
    .line 230
    move-result v9

    .line 231
    if-eqz v9, :cond_e

    .line 232
    .line 233
    iget-object v9, v2, Lity;->a:Lkny;

    .line 234
    .line 235
    iget-boolean v12, v6, Lipm;->c:Z

    .line 236
    .line 237
    if-eqz v12, :cond_8

    .line 238
    .line 239
    invoke-virtual {v6}, Lipm;->c()Z

    .line 240
    .line 241
    .line 242
    move-result v13

    .line 243
    if-nez v13, :cond_8

    .line 244
    .line 245
    move v13, v5

    .line 246
    goto :goto_3

    .line 247
    :cond_8
    move v13, v10

    .line 248
    :goto_3
    invoke-virtual {v9, v13, v10}, Lkny;->c(ZZ)V

    .line 249
    .line 250
    .line 251
    if-eqz v12, :cond_e

    .line 252
    .line 253
    iget-object v9, v6, Lipm;->j:Lkyd;

    .line 254
    .line 255
    if-nez v9, :cond_9

    .line 256
    .line 257
    const-string v12, "clientType"

    .line 258
    .line 259
    invoke-static {v12}, Lacyo;->i(Ljava/lang/String;)V

    .line 260
    .line 261
    .line 262
    :cond_9
    invoke-static {v9}, Lvki;->be(Lkyd;)Z

    .line 263
    .line 264
    .line 265
    move-result v9

    .line 266
    if-eqz v9, :cond_e

    .line 267
    .line 268
    iget-object v9, v2, Lity;->b:Liuc;

    .line 269
    .line 270
    iget-object v12, v2, Lity;->c:Landroid/content/Context;

    .line 271
    .line 272
    invoke-interface {v8}, Lomh;->g()Ljava/lang/Object;

    .line 273
    .line 274
    .line 275
    move-result-object v8

    .line 276
    check-cast v8, Ljava/lang/Boolean;

    .line 277
    .line 278
    invoke-virtual {v8}, Ljava/lang/Boolean;->booleanValue()Z

    .line 279
    .line 280
    .line 281
    move-result v8

    .line 282
    if-eqz v8, :cond_a

    .line 283
    .line 284
    sget-object v8, Lsnk;->U:Lomh;

    .line 285
    .line 286
    invoke-interface {v8}, Lomh;->g()Ljava/lang/Object;

    .line 287
    .line 288
    .line 289
    move-result-object v8

    .line 290
    check-cast v8, Ljava/lang/Boolean;

    .line 291
    .line 292
    invoke-virtual {v8}, Ljava/lang/Boolean;->booleanValue()Z

    .line 293
    .line 294
    .line 295
    move-result v8

    .line 296
    if-eqz v8, :cond_e

    .line 297
    .line 298
    :cond_a
    sget-object v8, Lipj;->r:Lomh;

    .line 299
    .line 300
    invoke-interface {v8}, Lomh;->g()Ljava/lang/Object;

    .line 301
    .line 302
    .line 303
    move-result-object v8

    .line 304
    check-cast v8, Ljava/lang/Boolean;

    .line 305
    .line 306
    invoke-virtual {v8}, Ljava/lang/Boolean;->booleanValue()Z

    .line 307
    .line 308
    .line 309
    move-result v8

    .line 310
    if-eqz v8, :cond_e

    .line 311
    .line 312
    iget-boolean v8, v9, Liuc;->e:Z

    .line 313
    .line 314
    if-eqz v8, :cond_e

    .line 315
    .line 316
    sget-object v8, Lrjp;->a:Lrjp;

    .line 317
    .line 318
    invoke-static {v8}, Lqpg;->f(Lqpc;)Z

    .line 319
    .line 320
    .line 321
    move-result v8

    .line 322
    if-eqz v8, :cond_e

    .line 323
    .line 324
    sget-object v8, Lrjb;->a:Lqpc;

    .line 325
    .line 326
    invoke-static {v8}, Lqpg;->f(Lqpc;)Z

    .line 327
    .line 328
    .line 329
    move-result v8

    .line 330
    if-eqz v8, :cond_e

    .line 331
    .line 332
    iget-object v8, v9, Liuc;->b:Lqzm;

    .line 333
    .line 334
    const-string v13, "voice_data_collection_banner_shown"

    .line 335
    .line 336
    invoke-virtual {v8, v13, v10, v10}, Lqzm;->am(Ljava/lang/String;ZZ)Z

    .line 337
    .line 338
    .line 339
    move-result v8

    .line 340
    if-nez v8, :cond_e

    .line 341
    .line 342
    if-eqz v12, :cond_e

    .line 343
    .line 344
    invoke-static {}, Lnrp;->I()Loyq;

    .line 345
    .line 346
    .line 347
    move-result-object v8

    .line 348
    const-string v13, "NGA_DATA_COLLECTION_BANNER"

    .line 349
    .line 350
    invoke-virtual {v8, v13}, Loyq;->s(Ljava/lang/String;)V

    .line 351
    .line 352
    .line 353
    const v13, 0x7f14169c

    .line 354
    .line 355
    .line 356
    invoke-virtual {v12, v13}, Landroid/content/Context;->getString(I)Ljava/lang/String;

    .line 357
    .line 358
    .line 359
    move-result-object v13

    .line 360
    invoke-virtual {v8, v13}, Loyq;->h(Ljava/lang/CharSequence;)V

    .line 361
    .line 362
    .line 363
    new-instance v13, Lkpj;

    .line 364
    .line 365
    invoke-direct {v13, v12, v8}, Lkpj;-><init>(Landroid/content/Context;Loyq;)V

    .line 366
    .line 367
    .line 368
    iget-object v8, v9, Liuc;->d:Lknn;

    .line 369
    .line 370
    new-instance v9, Laww;

    .line 371
    .line 372
    const/16 v12, 0x12

    .line 373
    .line 374
    invoke-direct {v9, v12}, Laww;-><init>(I)V

    .line 375
    .line 376
    .line 377
    invoke-interface {v13, v8, v9}, Lkpl;->j(Lkpk;Ljava/lang/Runnable;)Z

    .line 378
    .line 379
    .line 380
    goto :goto_6

    .line 381
    :cond_b
    invoke-virtual {v7}, Lipm;->d()Z

    .line 382
    .line 383
    .line 384
    move-result v8

    .line 385
    if-nez v8, :cond_e

    .line 386
    .line 387
    iget-object v8, v2, Lity;->c:Landroid/content/Context;

    .line 388
    .line 389
    if-eqz v8, :cond_e

    .line 390
    .line 391
    iget-object v9, v2, Lity;->a:Lkny;

    .line 392
    .line 393
    iget-boolean v12, v2, Lity;->e:Z

    .line 394
    .line 395
    if-eq v5, v12, :cond_c

    .line 396
    .line 397
    move v13, v5

    .line 398
    goto :goto_4

    .line 399
    :cond_c
    move v13, v11

    .line 400
    :goto_4
    iget-boolean v14, v7, Lipm;->c:Z

    .line 401
    .line 402
    if-eqz v12, :cond_d

    .line 403
    .line 404
    move-object v12, v4

    .line 405
    goto :goto_5

    .line 406
    :cond_d
    new-instance v12, Laww;

    .line 407
    .line 408
    const/16 v15, 0x11

    .line 409
    .line 410
    invoke-direct {v12, v15}, Laww;-><init>(I)V

    .line 411
    .line 412
    .line 413
    :goto_5
    iget-boolean v15, v6, Lipm;->l:Z

    .line 414
    .line 415
    invoke-virtual {v9, v8, v13, v14, v12}, Lkny;->q(Landroid/content/Context;IZLjava/lang/Runnable;)V

    .line 416
    .line 417
    .line 418
    iget-boolean v8, v2, Lity;->e:Z

    .line 419
    .line 420
    invoke-virtual {v2, v8}, Lity;->e(Z)V

    .line 421
    .line 422
    .line 423
    iget-object v8, v2, Lity;->b:Liuc;

    .line 424
    .line 425
    iput-boolean v5, v8, Liuc;->e:Z

    .line 426
    .line 427
    :cond_e
    :goto_6
    iget-object v8, v2, Lity;->b:Liuc;

    .line 428
    .line 429
    iget-boolean v9, v6, Lipm;->f:Z

    .line 430
    .line 431
    iget-object v8, v8, Liuc;->c:Lkot;

    .line 432
    .line 433
    iput-boolean v9, v8, Lkot;->k:Z

    .line 434
    .line 435
    iget-object v12, v8, Lkot;->d:Lkpl;

    .line 436
    .line 437
    if-eqz v12, :cond_10

    .line 438
    .line 439
    invoke-interface {v12}, Lkpl;->i()Z

    .line 440
    .line 441
    .line 442
    move-result v12

    .line 443
    if-eqz v12, :cond_10

    .line 444
    .line 445
    if-eqz v9, :cond_f

    .line 446
    .line 447
    iget-boolean v12, v8, Lkot;->e:Z

    .line 448
    .line 449
    if-nez v12, :cond_f

    .line 450
    .line 451
    move v12, v10

    .line 452
    goto :goto_7

    .line 453
    :cond_f
    move v12, v5

    .line 454
    :goto_7
    invoke-virtual {v8, v12}, Lkot;->k(Z)V

    .line 455
    .line 456
    .line 457
    :cond_10
    iget-boolean v7, v7, Lipm;->f:Z

    .line 458
    .line 459
    xor-int v8, v9, v7

    .line 460
    .line 461
    if-eqz v8, :cond_11

    .line 462
    .line 463
    invoke-virtual {v2}, Lity;->b()V

    .line 464
    .line 465
    .line 466
    :cond_11
    if-eq v9, v7, :cond_1d

    .line 467
    .line 468
    iget-object v7, v6, Lipm;->i:Lkxf;

    .line 469
    .line 470
    if-eqz v9, :cond_13

    .line 471
    .line 472
    iget-object v8, v0, Liqf;->l:Lpho;

    .line 473
    .line 474
    if-nez v8, :cond_12

    .line 475
    .line 476
    sget-object v4, Liqf;->a:Lxhg;

    .line 477
    .line 478
    invoke-virtual {v4}, Lxgw;->d()Lxhu;

    .line 479
    .line 480
    .line 481
    move-result-object v4

    .line 482
    check-cast v4, Lxhd;

    .line 483
    .line 484
    const/16 v7, 0x313

    .line 485
    .line 486
    const-string v8, "NgaExtension.java"

    .line 487
    .line 488
    const-string v12, "com/google/android/apps/inputmethod/libs/nga/impl/NgaExtension"

    .line 489
    .line 490
    const-string v13, "logDictationStateChanged"

    .line 491
    .line 492
    invoke-interface {v4, v12, v13, v7, v8}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 493
    .line 494
    .line 495
    move-result-object v4

    .line 496
    check-cast v4, Lxhd;

    .line 497
    .line 498
    const-string v7, "logDictationStateChanged called before onActivate or after onDeactivate. [SDG]"

    .line 499
    .line 500
    invoke-interface {v4, v7}, Lxhd;->t(Ljava/lang/String;)V

    .line 501
    .line 502
    .line 503
    move/from16 v16, v5

    .line 504
    .line 505
    const/16 v19, 0x4

    .line 506
    .line 507
    goto/16 :goto_d

    .line 508
    .line 509
    :cond_12
    move v8, v5

    .line 510
    goto :goto_8

    .line 511
    :cond_13
    move v8, v10

    .line 512
    :goto_8
    iget-object v12, v0, Liqf;->F:Lvon;

    .line 513
    .line 514
    if-nez v12, :cond_14

    .line 515
    .line 516
    iget-object v13, v0, Liqf;->l:Lpho;

    .line 517
    .line 518
    if-eqz v13, :cond_14

    .line 519
    .line 520
    iget-object v12, v0, Liqf;->f:Landroid/content/Context;

    .line 521
    .line 522
    new-instance v13, Lvon;

    .line 523
    .line 524
    new-instance v14, Liud;

    .line 525
    .line 526
    invoke-direct {v14}, Ljava/lang/Object;-><init>()V

    .line 527
    .line 528
    .line 529
    invoke-direct {v13, v12, v14}, Lvon;-><init>(Landroid/content/Context;Ltjg;)V

    .line 530
    .line 531
    .line 532
    iput-object v13, v0, Liqf;->F:Lvon;

    .line 533
    .line 534
    move-object v12, v13

    .line 535
    :cond_14
    if-eqz v12, :cond_15

    .line 536
    .line 537
    invoke-virtual {v12}, Lvon;->g()Z

    .line 538
    .line 539
    .line 540
    move-result v12

    .line 541
    if-eqz v12, :cond_15

    .line 542
    .line 543
    move v12, v5

    .line 544
    goto :goto_9

    .line 545
    :cond_15
    move v12, v10

    .line 546
    :goto_9
    if-eqz v8, :cond_19

    .line 547
    .line 548
    iget-object v8, v0, Liqf;->f:Landroid/content/Context;

    .line 549
    .line 550
    iget-object v13, v0, Liqf;->z:Lqhw;

    .line 551
    .line 552
    iget-boolean v14, v7, Lkxf;->j:Z

    .line 553
    .line 554
    iget-object v7, v7, Lkxf;->k:Laaxu;

    .line 555
    .line 556
    iget-object v15, v1, Liqo;->l:Lipm;

    .line 557
    .line 558
    iget-object v15, v15, Lipm;->j:Lkyd;

    .line 559
    .line 560
    move/from16 v16, v5

    .line 561
    .line 562
    iget-object v5, v0, Liqf;->j:Ltjc;

    .line 563
    .line 564
    invoke-static {}, Lmtq;->a()Lmsa;

    .line 565
    .line 566
    .line 567
    move-result-object v17

    .line 568
    invoke-static {}, Lphf;->g()Ljava/util/Locale;

    .line 569
    .line 570
    .line 571
    move-result-object v18

    .line 572
    invoke-static/range {v18 .. v18}, Lskw;->e(Ljava/util/Locale;)Lskw;

    .line 573
    .line 574
    .line 575
    move-result-object v18

    .line 576
    if-nez v8, :cond_16

    .line 577
    .line 578
    sget-object v8, Lxej;->a:Lxej;

    .line 579
    .line 580
    goto :goto_a

    .line 581
    :cond_16
    invoke-static {v8}, Lpiq;->F(Landroid/content/Context;)Lpiq;

    .line 582
    .line 583
    .line 584
    invoke-static {}, Laakf;->l()Lpho;

    .line 585
    .line 586
    .line 587
    move-result-object v8

    .line 588
    if-eqz v8, :cond_17

    .line 589
    .line 590
    invoke-interface {v8}, Lpho;->j()Lxaf;

    .line 591
    .line 592
    .line 593
    move-result-object v8

    .line 594
    goto :goto_a

    .line 595
    :cond_17
    sget-object v8, Lxej;->a:Lxej;

    .line 596
    .line 597
    :goto_a
    invoke-static {v12, v15, v5}, Lswj;->a(ZLkyd;Ltjc;)Lxwq;

    .line 598
    .line 599
    .line 600
    move-result-object v5

    .line 601
    sget-object v12, Lsni;->a:Lsni;

    .line 602
    .line 603
    invoke-static {v14}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;

    .line 604
    .line 605
    .line 606
    move-result-object v14

    .line 607
    const/4 v15, 0x6

    .line 608
    const/16 v19, 0x4

    .line 609
    .line 610
    new-array v2, v15, [Ljava/lang/Object;

    .line 611
    .line 612
    aput-object v18, v2, v10

    .line 613
    .line 614
    aput-object v8, v2, v16

    .line 615
    .line 616
    aput-object v17, v2, v11

    .line 617
    .line 618
    const/16 v20, 0x3

    .line 619
    .line 620
    aput-object v14, v2, v20

    .line 621
    .line 622
    aput-object v7, v2, v19

    .line 623
    .line 624
    const/4 v7, 0x5

    .line 625
    aput-object v5, v2, v7

    .line 626
    .line 627
    invoke-interface {v13, v12, v2}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 628
    .line 629
    .line 630
    sget-object v2, Lsmt;->b:Lsmt;

    .line 631
    .line 632
    invoke-static {}, Lpgm;->a()Lpfx;

    .line 633
    .line 634
    .line 635
    move-result-object v12

    .line 636
    if-eqz v12, :cond_18

    .line 637
    .line 638
    invoke-virtual {v12}, Lpfx;->n()Z

    .line 639
    .line 640
    .line 641
    move-result v12

    .line 642
    if-nez v12, :cond_18

    .line 643
    .line 644
    move v12, v10

    .line 645
    goto :goto_b

    .line 646
    :cond_18
    move/from16 v12, v16

    .line 647
    .line 648
    :goto_b
    invoke-static {v12}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;

    .line 649
    .line 650
    .line 651
    move-result-object v12

    .line 652
    new-array v14, v15, [Ljava/lang/Object;

    .line 653
    .line 654
    aput-object v18, v14, v10

    .line 655
    .line 656
    aput-object v8, v14, v16

    .line 657
    .line 658
    aput-object v5, v14, v11

    .line 659
    .line 660
    aput-object v4, v14, v20

    .line 661
    .line 662
    aput-object v12, v14, v19

    .line 663
    .line 664
    aput-object v17, v14, v7

    .line 665
    .line 666
    invoke-interface {v13, v2, v14}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 667
    .line 668
    .line 669
    goto :goto_d

    .line 670
    :cond_19
    move/from16 v16, v5

    .line 671
    .line 672
    const/16 v19, 0x4

    .line 673
    .line 674
    iget-object v2, v0, Liqf;->z:Lqhw;

    .line 675
    .line 676
    iget-object v5, v1, Liqo;->l:Lipm;

    .line 677
    .line 678
    iget-object v5, v5, Lipm;->j:Lkyd;

    .line 679
    .line 680
    iget-object v7, v0, Liqf;->j:Ltjc;

    .line 681
    .line 682
    iget-object v8, v0, Liqf;->B:Labat;

    .line 683
    .line 684
    if-nez v8, :cond_1a

    .line 685
    .line 686
    sget-object v8, Lsna;->j:Lsna;

    .line 687
    .line 688
    goto :goto_c

    .line 689
    :cond_1a
    invoke-virtual {v8}, Labat;->ordinal()I

    .line 690
    .line 691
    .line 692
    move-result v8

    .line 693
    const/16 v13, 0xe

    .line 694
    .line 695
    if-eq v8, v13, :cond_1b

    .line 696
    .line 697
    packed-switch v8, :pswitch_data_0

    .line 698
    .line 699
    .line 700
    sget-object v8, Lsna;->j:Lsna;

    .line 701
    .line 702
    goto :goto_c

    .line 703
    :pswitch_0
    sget-object v8, Lsna;->h:Lsna;

    .line 704
    .line 705
    goto :goto_c

    .line 706
    :pswitch_1
    sget-object v8, Lsna;->l:Lsna;

    .line 707
    .line 708
    goto :goto_c

    .line 709
    :pswitch_2
    sget-object v8, Lsna;->m:Lsna;

    .line 710
    .line 711
    goto :goto_c

    .line 712
    :pswitch_3
    sget-object v8, Lsna;->k:Lsna;

    .line 713
    .line 714
    goto :goto_c

    .line 715
    :cond_1b
    sget-object v8, Lsna;->b:Lsna;

    .line 716
    .line 717
    :goto_c
    invoke-static {}, Lmtq;->a()Lmsa;

    .line 718
    .line 719
    .line 720
    move-result-object v13

    .line 721
    invoke-static {v12, v5, v7}, Lswj;->a(ZLkyd;Ltjc;)Lxwq;

    .line 722
    .line 723
    .line 724
    move-result-object v5

    .line 725
    new-array v7, v11, [Ljava/lang/Object;

    .line 726
    .line 727
    aput-object v5, v7, v16

    .line 728
    .line 729
    sget-object v5, Lsni;->b:Lsni;

    .line 730
    .line 731
    aput-object v13, v7, v10

    .line 732
    .line 733
    new-array v12, v11, [Ljava/lang/Object;

    .line 734
    .line 735
    aput-object v13, v12, v10

    .line 736
    .line 737
    invoke-interface {v2, v5, v7}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 738
    .line 739
    .line 740
    sget-object v5, Lsmt;->c:Lsmt;

    .line 741
    .line 742
    aput-object v8, v12, v16

    .line 743
    .line 744
    invoke-interface {v2, v5, v12}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 745
    .line 746
    .line 747
    iput-object v4, v0, Liqf;->B:Labat;

    .line 748
    .line 749
    :goto_d
    if-eqz v3, :cond_1c

    .line 750
    .line 751
    invoke-virtual {v3, v9}, Lcom/google/android/apps/inputmethod/libs/nga/impl/input/NgaInputManager;->d(Z)V

    .line 752
    .line 753
    .line 754
    :cond_1c
    if-eqz v9, :cond_1e

    .line 755
    .line 756
    iput-boolean v10, v1, Liqo;->n:Z

    .line 757
    .line 758
    goto :goto_e

    .line 759
    :cond_1d
    move/from16 v16, v5

    .line 760
    .line 761
    const/16 v19, 0x4

    .line 762
    .line 763
    :cond_1e
    :goto_e
    iget-object v1, v0, Liqf;->c:Lisk;

    .line 764
    .line 765
    iget-object v2, v1, Lisk;->e:Ljava/util/concurrent/atomic/AtomicBoolean;

    .line 766
    .line 767
    invoke-virtual {v2}, Ljava/util/concurrent/atomic/AtomicBoolean;->get()Z

    .line 768
    .line 769
    .line 770
    move-result v3

    .line 771
    if-nez v3, :cond_20

    .line 772
    .line 773
    if-eqz v9, :cond_1f

    .line 774
    .line 775
    invoke-virtual {v1}, Lisk;->e()V

    .line 776
    .line 777
    .line 778
    move/from16 v5, v16

    .line 779
    .line 780
    goto :goto_10

    .line 781
    :cond_1f
    move v3, v10

    .line 782
    goto :goto_f

    .line 783
    :cond_20
    move v3, v9

    .line 784
    :goto_f
    invoke-virtual {v2}, Ljava/util/concurrent/atomic/AtomicBoolean;->get()Z

    .line 785
    .line 786
    .line 787
    move-result v4

    .line 788
    if-eqz v4, :cond_22

    .line 789
    .line 790
    if-nez v3, :cond_22

    .line 791
    .line 792
    iget-object v4, v1, Lisk;->i:Ljava/lang/String;

    .line 793
    .line 794
    invoke-virtual {v1, v4}, Lisk;->a(Ljava/lang/String;)Lisi;

    .line 795
    .line 796
    .line 797
    move-result-object v4

    .line 798
    sget-object v5, Lisi;->d:Lisi;

    .line 799
    .line 800
    if-ne v4, v5, :cond_22

    .line 801
    .line 802
    iget v4, v1, Lisk;->n:I

    .line 803
    .line 804
    move/from16 v5, v19

    .line 805
    .line 806
    if-ne v4, v5, :cond_22

    .line 807
    .line 808
    sget-object v4, Lisk;->a:Lxhg;

    .line 809
    .line 810
    invoke-virtual {v4}, Lxgw;->b()Lxhu;

    .line 811
    .line 812
    .line 813
    move-result-object v4

    .line 814
    check-cast v4, Lxhd;

    .line 815
    .line 816
    const/16 v5, 0xdf

    .line 817
    .line 818
    const-string v7, "SuffixDeletionLogger.java"

    .line 819
    .line 820
    const-string v8, "com/google/android/apps/inputmethod/libs/nga/impl/logging/SuffixDeletionLogger"

    .line 821
    .line 822
    const-string v12, "onDictatingStateChanged"

    .line 823
    .line 824
    invoke-interface {v4, v8, v12, v5, v7}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 825
    .line 826
    .line 827
    move-result-object v4

    .line 828
    check-cast v4, Lxhd;

    .line 829
    .line 830
    iget-object v5, v1, Lisk;->i:Ljava/lang/String;

    .line 831
    .line 832
    const-string v7, "Detected dictation stop as confirmation for false negative command \'%s\' [SDG]"

    .line 833
    .line 834
    invoke-interface {v4, v7, v5}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 835
    .line 836
    .line 837
    invoke-virtual {v1}, Lisk;->f()Z

    .line 838
    .line 839
    .line 840
    move-result v4

    .line 841
    if-eqz v4, :cond_21

    .line 842
    .line 843
    iget-object v4, v1, Lisk;->f:Lqhw;

    .line 844
    .line 845
    sget-object v5, Lsni;->o:Lsni;

    .line 846
    .line 847
    iget-object v7, v1, Lisk;->j:Lkzn;

    .line 848
    .line 849
    iget-object v8, v1, Lisk;->i:Ljava/lang/String;

    .line 850
    .line 851
    new-array v11, v11, [Ljava/lang/Object;

    .line 852
    .line 853
    aput-object v7, v11, v10

    .line 854
    .line 855
    aput-object v8, v11, v16

    .line 856
    .line 857
    invoke-interface {v4, v5, v11}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 858
    .line 859
    .line 860
    :cond_21
    invoke-virtual {v1}, Lisk;->e()V

    .line 861
    .line 862
    .line 863
    :cond_22
    move v5, v3

    .line 864
    :goto_10
    invoke-virtual {v2, v5}, Ljava/util/concurrent/atomic/AtomicBoolean;->set(Z)V

    .line 865
    .line 866
    .line 867
    iget-object v0, v0, Liqf;->b:Lirw;

    .line 868
    .line 869
    iget-object v0, v0, Lirw;->f:Ljava/util/concurrent/atomic/AtomicBoolean;

    .line 870
    .line 871
    invoke-virtual {v0, v9}, Ljava/util/concurrent/atomic/AtomicBoolean;->set(Z)V

    .line 872
    .line 873
    .line 874
    invoke-static {}, Lqpm;->c()Lqpm;

    .line 875
    .line 876
    .line 877
    move-result-object v0

    .line 878
    new-instance v1, Lipo;

    .line 879
    .line 880
    invoke-direct {v1, v6}, Lipo;-><init>(Lipm;)V

    .line 881
    .line 882
    .line 883
    const-string v2, "NgaStateNotification.notifyState->NotificationCenter.notify"

    .line 884
    .line 885
    invoke-static {v2}, Landroid/os/Trace;->beginSection(Ljava/lang/String;)V

    .line 886
    .line 887
    .line 888
    :try_start_0
    invoke-virtual {v0, v1}, Lqpm;->k(Lqph;)Z
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 889
    .line 890
    .line 891
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 892
    .line 893
    .line 894
    return-void

    .line 895
    :catchall_0
    move-exception v0

    .line 896
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 897
    .line 898
    .line 899
    throw v0

    .line 900
    nop

    .line 901
    :pswitch_data_0
    .packed-switch 0x13
        :pswitch_3
        :pswitch_2
        :pswitch_1
        :pswitch_0
    .end packed-switch
.end method

.method public final f(Lest;)V
    .locals 0

    .line 1
    iget-object p0, p0, Liqf;->h:Litc;

    .line 2
    .line 3
    invoke-interface {p0, p1}, Litc;->e(Lest;)V

    .line 4
    .line 5
    .line 6
    return-void
.end method

.method public final g(Lkxj;)V
    .locals 10

    .line 1
    iget-object v0, p0, Liqf;->d:Liqo;

    .line 2
    .line 3
    const/4 v1, 0x1

    .line 4
    invoke-virtual {v0, v1}, Liqo;->f(Z)Z

    .line 5
    .line 6
    .line 7
    move-result v2

    .line 8
    if-eqz v2, :cond_0

    .line 9
    .line 10
    invoke-virtual {p0}, Liqf;->e()V

    .line 11
    .line 12
    .line 13
    :cond_0
    iput-object p1, v0, Liqo;->p:Lkxj;

    .line 14
    .line 15
    sget-object v2, Liqo;->a:Lxhg;

    .line 16
    .line 17
    invoke-virtual {v2}, Lxgw;->b()Lxhu;

    .line 18
    .line 19
    .line 20
    move-result-object v3

    .line 21
    check-cast v3, Lxhd;

    .line 22
    .line 23
    const/16 v4, 0xc3

    .line 24
    .line 25
    const-string v5, "com/google/android/apps/inputmethod/libs/nga/impl/NgaStateManager"

    .line 26
    .line 27
    const-string v6, "setAssistantDictationEligibility"

    .line 28
    .line 29
    const-string v7, "NgaStateManager.java"

    .line 30
    .line 31
    invoke-interface {v3, v5, v6, v4, v7}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 32
    .line 33
    .line 34
    move-result-object v3

    .line 35
    check-cast v3, Lxhd;

    .line 36
    .line 37
    iget v4, p1, Lkxj;->c:I

    .line 38
    .line 39
    const-string v8, "AssistantDictationEligibility = %s [SDG]"

    .line 40
    .line 41
    invoke-interface {v3, v8, v4}, Lxhd;->u(Ljava/lang/String;I)V

    .line 42
    .line 43
    .line 44
    iget-object v3, v0, Liqo;->r:Ljcv;

    .line 45
    .line 46
    iget-object v3, v3, Ljcv;->b:Ljava/lang/Object;

    .line 47
    .line 48
    check-cast v3, Ljava/util/concurrent/atomic/AtomicReference;

    .line 49
    .line 50
    invoke-virtual {v3, p1}, Ljava/util/concurrent/atomic/AtomicReference;->set(Ljava/lang/Object;)V

    .line 51
    .line 52
    .line 53
    iget v3, p1, Lkxj;->c:I

    .line 54
    .line 55
    invoke-static {v3}, Lkxh;->b(I)Lkxh;

    .line 56
    .line 57
    .line 58
    move-result-object v3

    .line 59
    if-nez v3, :cond_1

    .line 60
    .line 61
    sget-object v3, Lkxh;->T:Lkxh;

    .line 62
    .line 63
    :cond_1
    invoke-static {v3}, Liqo;->a(Lkxh;)Lkxh;

    .line 64
    .line 65
    .line 66
    move-result-object v3

    .line 67
    iput-object v3, v0, Liqo;->d:Lkxh;

    .line 68
    .line 69
    new-instance v3, Laaxt;

    .line 70
    .line 71
    iget-object v4, p1, Lkxj;->e:Laayf;

    .line 72
    .line 73
    sget-object v8, Lkxj;->j:Laaxp;

    .line 74
    .line 75
    invoke-direct {v3, v4, v8}, Laaxt;-><init>(Ljava/util/Map;Laaxp;)V

    .line 76
    .line 77
    .line 78
    invoke-static {v3}, Lj$/util/DesugarCollections;->unmodifiableMap(Ljava/util/Map;)Ljava/util/Map;

    .line 79
    .line 80
    .line 81
    move-result-object v3

    .line 82
    new-instance v4, Lwza;

    .line 83
    .line 84
    const/4 v8, 0x4

    .line 85
    invoke-direct {v4, v8}, Lwza;-><init>(I)V

    .line 86
    .line 87
    .line 88
    new-instance v8, Liqn;

    .line 89
    .line 90
    const/4 v9, 0x0

    .line 91
    invoke-direct {v8, v4, v9}, Liqn;-><init>(Ljava/lang/Object;I)V

    .line 92
    .line 93
    .line 94
    invoke-static {v3, v8}, Lj$/util/Map$-EL;->forEach(Ljava/util/Map;Ljava/util/function/BiConsumer;)V

    .line 95
    .line 96
    .line 97
    invoke-virtual {v4, v9}, Lwza;->f(Z)Lwze;

    .line 98
    .line 99
    .line 100
    move-result-object v3

    .line 101
    iput-object v3, v0, Liqo;->b:Lwze;

    .line 102
    .line 103
    iget v3, p1, Lkxj;->d:I

    .line 104
    .line 105
    invoke-static {v3}, Lkxh;->b(I)Lkxh;

    .line 106
    .line 107
    .line 108
    move-result-object v3

    .line 109
    if-nez v3, :cond_2

    .line 110
    .line 111
    sget-object v3, Lkxh;->T:Lkxh;

    .line 112
    .line 113
    :cond_2
    invoke-static {v3}, Liqo;->a(Lkxh;)Lkxh;

    .line 114
    .line 115
    .line 116
    move-result-object v3

    .line 117
    iput-object v3, v0, Liqo;->c:Lkxh;

    .line 118
    .line 119
    invoke-virtual {v2}, Lxgw;->b()Lxhu;

    .line 120
    .line 121
    .line 122
    move-result-object v3

    .line 123
    check-cast v3, Lxhd;

    .line 124
    .line 125
    const/16 v4, 0xcb

    .line 126
    .line 127
    invoke-interface {v3, v5, v6, v4, v7}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 128
    .line 129
    .line 130
    move-result-object v3

    .line 131
    check-cast v3, Lxhd;

    .line 132
    .line 133
    iget v4, p1, Lkxj;->d:I

    .line 134
    .line 135
    const-string v8, "AssistantDictationEligibility(inputField) = %s [SDG]"

    .line 136
    .line 137
    invoke-interface {v3, v8, v4}, Lxhd;->u(Ljava/lang/String;I)V

    .line 138
    .line 139
    .line 140
    iput-boolean v1, v0, Liqo;->e:Z

    .line 141
    .line 142
    iget-object v1, p1, Lkxj;->h:Lkxf;

    .line 143
    .line 144
    if-nez v1, :cond_3

    .line 145
    .line 146
    sget-object v1, Lkxf;->a:Lkxf;

    .line 147
    .line 148
    :cond_3
    iput-object v1, v0, Liqo;->k:Lkxf;

    .line 149
    .line 150
    iget-boolean v1, v0, Liqo;->o:Z

    .line 151
    .line 152
    if-nez v1, :cond_7

    .line 153
    .line 154
    iget-object v1, v0, Liqo;->d:Lkxh;

    .line 155
    .line 156
    sget-object v3, Lkxh;->b:Lkxh;

    .line 157
    .line 158
    invoke-static {v1, v3}, Lj$/util/Objects;->equals(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 159
    .line 160
    .line 161
    move-result v1

    .line 162
    if-eqz v1, :cond_4

    .line 163
    .line 164
    sget-object p1, Lkyd;->b:Lkyd;

    .line 165
    .line 166
    iput-object p1, v0, Liqo;->q:Lkyd;

    .line 167
    .line 168
    goto :goto_0

    .line 169
    :cond_4
    sget-object v1, Lsnk;->Q:Lomh;

    .line 170
    .line 171
    invoke-interface {v1}, Lomh;->g()Ljava/lang/Object;

    .line 172
    .line 173
    .line 174
    move-result-object v1

    .line 175
    check-cast v1, Ljava/lang/Boolean;

    .line 176
    .line 177
    invoke-virtual {v1}, Ljava/lang/Boolean;->booleanValue()Z

    .line 178
    .line 179
    .line 180
    move-result v1

    .line 181
    if-eqz v1, :cond_7

    .line 182
    .line 183
    iget-object v1, p1, Lkxj;->i:Lkyv;

    .line 184
    .line 185
    if-nez v1, :cond_5

    .line 186
    .line 187
    sget-object v1, Lkyv;->a:Lkyv;

    .line 188
    .line 189
    :cond_5
    iget v1, v1, Lkyv;->b:I

    .line 190
    .line 191
    invoke-static {v1}, Lkxh;->b(I)Lkxh;

    .line 192
    .line 193
    .line 194
    move-result-object v1

    .line 195
    if-nez v1, :cond_6

    .line 196
    .line 197
    sget-object v1, Lkxh;->T:Lkxh;

    .line 198
    .line 199
    :cond_6
    invoke-static {v1}, Liqo;->a(Lkxh;)Lkxh;

    .line 200
    .line 201
    .line 202
    move-result-object v1

    .line 203
    invoke-static {v1, v3}, Lj$/util/Objects;->equals(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 204
    .line 205
    .line 206
    move-result v1

    .line 207
    if-eqz v1, :cond_7

    .line 208
    .line 209
    invoke-virtual {v2}, Lxgw;->b()Lxhu;

    .line 210
    .line 211
    .line 212
    move-result-object v1

    .line 213
    check-cast v1, Lxhd;

    .line 214
    .line 215
    const/16 v2, 0xd9

    .line 216
    .line 217
    invoke-interface {v1, v5, v6, v2, v7}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 218
    .line 219
    .line 220
    move-result-object v1

    .line 221
    check-cast v1, Lxhd;

    .line 222
    .line 223
    const-string v2, "Flag is enabled and limited features dictation is eligible; Setting the client type to regular dictation for fallback [SDG]"

    .line 224
    .line 225
    invoke-interface {v1, v2}, Lxhd;->t(Ljava/lang/String;)V

    .line 226
    .line 227
    .line 228
    invoke-virtual {v0, p1}, Liqo;->c(Lkxj;)V

    .line 229
    .line 230
    .line 231
    :cond_7
    :goto_0
    iget-boolean p1, v0, Liqo;->i:Z

    .line 232
    .line 233
    if-nez p1, :cond_8

    .line 234
    .line 235
    invoke-virtual {v0}, Liqo;->b()V

    .line 236
    .line 237
    .line 238
    :cond_8
    invoke-virtual {v0}, Liqo;->d()Z

    .line 239
    .line 240
    .line 241
    move-result p1

    .line 242
    if-eqz p1, :cond_9

    .line 243
    .line 244
    invoke-virtual {p0}, Liqf;->e()V

    .line 245
    .line 246
    .line 247
    :cond_9
    iget-object p1, v0, Liqo;->l:Lipm;

    .line 248
    .line 249
    iget-boolean p1, p1, Lipm;->d:Z

    .line 250
    .line 251
    if-nez p1, :cond_a

    .line 252
    .line 253
    iget-object p1, p0, Liqf;->G:Llut;

    .line 254
    .line 255
    invoke-virtual {p1}, Llut;->H()Z

    .line 256
    .line 257
    .line 258
    move-result p1

    .line 259
    if-nez p1, :cond_a

    .line 260
    .line 261
    sget-object p1, Lsnk;->Q:Lomh;

    .line 262
    .line 263
    invoke-interface {p1}, Lomh;->g()Ljava/lang/Object;

    .line 264
    .line 265
    .line 266
    move-result-object p1

    .line 267
    check-cast p1, Ljava/lang/Boolean;

    .line 268
    .line 269
    invoke-virtual {p1}, Ljava/lang/Boolean;->booleanValue()Z

    .line 270
    .line 271
    .line 272
    move-result p1

    .line 273
    if-nez p1, :cond_a

    .line 274
    .line 275
    sget-object p1, Liqf;->a:Lxhg;

    .line 276
    .line 277
    invoke-virtual {p1}, Lxgw;->d()Lxhu;

    .line 278
    .line 279
    .line 280
    move-result-object p1

    .line 281
    check-cast p1, Lxhd;

    .line 282
    .line 283
    const/16 v0, 0x3e0

    .line 284
    .line 285
    const-string v1, "NgaExtension.java"

    .line 286
    .line 287
    const-string v2, "com/google/android/apps/inputmethod/libs/nga/impl/NgaExtension"

    .line 288
    .line 289
    const-string v3, "onEligibilityUpdated"

    .line 290
    .line 291
    invoke-interface {p1, v2, v3, v0, v1}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 292
    .line 293
    .line 294
    move-result-object p1

    .line 295
    check-cast p1, Lxhd;

    .line 296
    .line 297
    const-string v0, "Disconnecting KeyboardService as dictation is not eligible. [SDG]"

    .line 298
    .line 299
    invoke-interface {p1, v0}, Lxhd;->t(Ljava/lang/String;)V

    .line 300
    .line 301
    .line 302
    iget-object p0, p0, Liqf;->h:Litc;

    .line 303
    .line 304
    invoke-interface {p0}, Litc;->a()V

    .line 305
    .line 306
    .line 307
    :cond_a
    return-void
.end method

.method public final h(Z)V
    .locals 1

    .line 1
    iget-object p0, p0, Liqf;->C:Lity;

    .line 2
    .line 3
    iget-object p0, p0, Lity;->a:Lkny;

    .line 4
    .line 5
    invoke-static {}, Lkny;->b()Lqgi;

    .line 6
    .line 7
    .line 8
    move-result-object v0

    .line 9
    invoke-virtual {p0, v0}, Lkny;->a(Lqgi;)Lkno;

    .line 10
    .line 11
    .line 12
    move-result-object p0

    .line 13
    if-eqz p0, :cond_0

    .line 14
    .line 15
    invoke-interface {p0, p1}, Lkno;->k(Z)V

    .line 16
    .line 17
    .line 18
    :cond_0
    return-void
.end method

.method public final i(Labna;Ljava/lang/String;)V
    .locals 0

    .line 1
    iget-object p0, p0, Liqf;->i:Lisn;

    .line 2
    .line 3
    if-eqz p0, :cond_0

    .line 4
    .line 5
    invoke-interface {p0, p1, p2}, Lisn;->c(Labna;Ljava/lang/String;)V

    .line 6
    .line 7
    .line 8
    :cond_0
    return-void
.end method

.method public final j(Lkya;Z)V
    .locals 3

    .line 1
    iget-object v0, p0, Liqf;->i:Lisn;

    .line 2
    .line 3
    if-eqz v0, :cond_3

    .line 4
    .line 5
    iget v1, p1, Lkya;->b:I

    .line 6
    .line 7
    const/4 v2, 0x2

    .line 8
    if-ne v1, v2, :cond_0

    .line 9
    .line 10
    const-string p1, "keypress"

    .line 11
    .line 12
    goto :goto_0

    .line 13
    :cond_0
    const/4 v2, 0x1

    .line 14
    if-ne v1, v2, :cond_2

    .line 15
    .line 16
    iget-object p1, p1, Lkya;->c:Ljava/lang/Object;

    .line 17
    .line 18
    check-cast p1, Ljava/lang/Integer;

    .line 19
    .line 20
    invoke-virtual {p1}, Ljava/lang/Integer;->intValue()I

    .line 21
    .line 22
    .line 23
    move-result p1

    .line 24
    invoke-static {p1}, Lktq;->f(I)I

    .line 25
    .line 26
    .line 27
    move-result p1

    .line 28
    if-eqz p1, :cond_1

    .line 29
    .line 30
    move v2, p1

    .line 31
    :cond_1
    invoke-static {v2}, Lktq;->d(I)Ljava/lang/String;

    .line 32
    .line 33
    .line 34
    move-result-object p1

    .line 35
    goto :goto_0

    .line 36
    :cond_2
    const-string p1, "unknown"

    .line 37
    .line 38
    :goto_0
    iget-object p0, p0, Liqf;->o:Ljava/lang/String;

    .line 39
    .line 40
    new-instance v1, Litf;

    .line 41
    .line 42
    check-cast v0, Litj;

    .line 43
    .line 44
    invoke-direct {v1, v0, p1, p2, p0}, Litf;-><init>(Litj;Ljava/lang/String;ZLjava/lang/String;)V

    .line 45
    .line 46
    .line 47
    iget-object p0, v0, Litj;->i:Ljava/util/concurrent/Executor;

    .line 48
    .line 49
    invoke-static {v1, p0}, Lxku;->am(Ljava/util/concurrent/Callable;Ljava/util/concurrent/Executor;)Lycb;

    .line 50
    .line 51
    .line 52
    move-result-object p1

    .line 53
    new-instance p2, Lfli;

    .line 54
    .line 55
    const/16 v1, 0x9

    .line 56
    .line 57
    invoke-direct {p2, v0, v1}, Lfli;-><init>(Litj;I)V

    .line 58
    .line 59
    .line 60
    invoke-static {p1, p2, p0}, Lxku;->au(Lycb;Lybn;Ljava/util/concurrent/Executor;)V

    .line 61
    .line 62
    .line 63
    :cond_3
    return-void
.end method

.method public final k()V
    .locals 6

    .line 1
    iget-object v0, p0, Liqf;->e:Liqm;

    .line 2
    .line 3
    invoke-virtual {v0}, Liqm;->b()V

    .line 4
    .line 5
    .line 6
    sget-object v0, Lsnk;->Q:Lomh;

    .line 7
    .line 8
    invoke-interface {v0}, Lomh;->g()Ljava/lang/Object;

    .line 9
    .line 10
    .line 11
    move-result-object v0

    .line 12
    check-cast v0, Ljava/lang/Boolean;

    .line 13
    .line 14
    invoke-virtual {v0}, Ljava/lang/Boolean;->booleanValue()Z

    .line 15
    .line 16
    .line 17
    move-result v0

    .line 18
    if-eqz v0, :cond_1

    .line 19
    .line 20
    iget-object p0, p0, Liqf;->j:Ltjc;

    .line 21
    .line 22
    iget-object v0, p0, Ltjc;->d:Ljava/util/concurrent/atomic/AtomicReference;

    .line 23
    .line 24
    invoke-virtual {v0}, Ljava/util/concurrent/atomic/AtomicReference;->get()Ljava/lang/Object;

    .line 25
    .line 26
    .line 27
    move-result-object v0

    .line 28
    check-cast v0, Lwyx;

    .line 29
    .line 30
    invoke-virtual {v0}, Lwyx;->isEmpty()Z

    .line 31
    .line 32
    .line 33
    move-result v1

    .line 34
    if-nez v1, :cond_0

    .line 35
    .line 36
    iget-object p0, p0, Ltjc;->c:Ljava/util/concurrent/atomic/AtomicReference;

    .line 37
    .line 38
    const/4 v1, 0x0

    .line 39
    invoke-virtual {v0, v1}, Lwyx;->get(I)Ljava/lang/Object;

    .line 40
    .line 41
    .line 42
    move-result-object v2

    .line 43
    check-cast v2, Lkxe;

    .line 44
    .line 45
    invoke-virtual {p0, v2}, Ljava/util/concurrent/atomic/AtomicReference;->set(Ljava/lang/Object;)V

    .line 46
    .line 47
    .line 48
    sget-object p0, Ltjc;->a:Lxhg;

    .line 49
    .line 50
    invoke-virtual {p0}, Lxgw;->b()Lxhu;

    .line 51
    .line 52
    .line 53
    move-result-object p0

    .line 54
    check-cast p0, Lxhd;

    .line 55
    .line 56
    const/16 v2, 0x7b

    .line 57
    .line 58
    const-string v3, "AsrProviderChoice.java"

    .line 59
    .line 60
    const-string v4, "com/google/android/libraries/inputmethod/voice/smartdictation/service/shared/AsrProviderChoice"

    .line 61
    .line 62
    const-string v5, "resetFallbackProvider"

    .line 63
    .line 64
    invoke-interface {p0, v4, v5, v2, v3}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 65
    .line 66
    .line 67
    move-result-object p0

    .line 68
    check-cast p0, Lxhd;

    .line 69
    .line 70
    invoke-virtual {v0, v1}, Lwyx;->get(I)Ljava/lang/Object;

    .line 71
    .line 72
    .line 73
    move-result-object v0

    .line 74
    const-string v1, "Reset chosen fallback ASR provider to: %s [SD]"

    .line 75
    .line 76
    invoke-interface {p0, v1, v0}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 77
    .line 78
    .line 79
    goto :goto_0

    .line 80
    :cond_0
    iget-object p0, p0, Ltjc;->c:Ljava/util/concurrent/atomic/AtomicReference;

    .line 81
    .line 82
    sget-object v0, Lkxe;->a:Lkxe;

    .line 83
    .line 84
    invoke-virtual {p0, v0}, Ljava/util/concurrent/atomic/AtomicReference;->set(Ljava/lang/Object;)V

    .line 85
    .line 86
    .line 87
    :cond_1
    :goto_0
    return-void
.end method

.method public final l(Lkyl;)V
    .locals 0

    .line 1
    iget-object p0, p0, Liqf;->h:Litc;

    .line 2
    .line 3
    invoke-interface {p0, p1}, Litc;->j(Lkyl;)V

    .line 4
    .line 5
    .line 6
    return-void
.end method

.method public final m()Z
    .locals 3

    .line 1
    iget-object v0, p0, Liqf;->h:Litc;

    .line 2
    .line 3
    check-cast v0, Lisv;

    .line 4
    .line 5
    iget-boolean v1, v0, Lisv;->f:Z

    .line 6
    .line 7
    if-eqz v1, :cond_0

    .line 8
    .line 9
    const/4 p0, 0x1

    .line 10
    goto :goto_0

    .line 11
    :cond_0
    sget-object v1, Lsnk;->Q:Lomh;

    .line 12
    .line 13
    invoke-interface {v1}, Lomh;->g()Ljava/lang/Object;

    .line 14
    .line 15
    .line 16
    move-result-object v1

    .line 17
    check-cast v1, Ljava/lang/Boolean;

    .line 18
    .line 19
    invoke-virtual {v1}, Ljava/lang/Boolean;->booleanValue()Z

    .line 20
    .line 21
    .line 22
    move-result v1

    .line 23
    const/4 v2, 0x0

    .line 24
    if-nez v1, :cond_1

    .line 25
    .line 26
    iget-object v1, p0, Liqf;->G:Llut;

    .line 27
    .line 28
    invoke-virtual {v1}, Llut;->H()Z

    .line 29
    .line 30
    .line 31
    move-result v1

    .line 32
    if-nez v1, :cond_1

    .line 33
    .line 34
    iget-object p0, p0, Liqf;->I:Ljcv;

    .line 35
    .line 36
    invoke-virtual {p0}, Ljcv;->a()Z

    .line 37
    .line 38
    .line 39
    move-result p0

    .line 40
    if-nez p0, :cond_2

    .line 41
    .line 42
    :cond_1
    invoke-virtual {v0}, Lisv;->k()V

    .line 43
    .line 44
    .line 45
    :cond_2
    move p0, v2

    .line 46
    :goto_0
    return p0
.end method

.method public final n(Litc;Lcom/google/android/apps/inputmethod/libs/nga/impl/input/NgaInputManager;)V
    .locals 3

    .line 1
    iget-object v0, p0, Liqf;->d:Liqo;

    .line 2
    .line 3
    iget-object v0, v0, Liqo;->l:Lipm;

    .line 4
    .line 5
    iget-boolean v0, v0, Lipm;->f:Z

    .line 6
    .line 7
    if-eqz v0, :cond_2

    .line 8
    .line 9
    iget-object v0, p2, Lcom/google/android/apps/inputmethod/libs/nga/impl/input/NgaInputManager;->j:Lj$/util/Optional;

    .line 10
    .line 11
    const/4 v1, 0x1

    .line 12
    invoke-virtual {v0}, Lj$/util/Optional;->isPresent()Z

    .line 13
    .line 14
    .line 15
    move-result v2

    .line 16
    if-ne v1, v2, :cond_1

    .line 17
    .line 18
    invoke-virtual {v0}, Lj$/util/Optional;->get()Ljava/lang/Object;

    .line 19
    .line 20
    .line 21
    move-result-object v0

    .line 22
    check-cast v0, Lhez;

    .line 23
    .line 24
    iget-object v1, v0, Lhez;->q:Liqr;

    .line 25
    .line 26
    if-eqz v1, :cond_0

    .line 27
    .line 28
    invoke-interface {v1}, Liqr;->e()V

    .line 29
    .line 30
    .line 31
    :cond_0
    const/4 v1, 0x2

    .line 32
    invoke-virtual {v0, v1}, Lhez;->h(I)V

    .line 33
    .line 34
    .line 35
    :cond_1
    invoke-virtual {p2}, Lcom/google/android/apps/inputmethod/libs/nga/impl/input/NgaInputManager;->i()V

    .line 36
    .line 37
    .line 38
    const/4 v0, 0x0

    .line 39
    iput-boolean v0, p2, Lcom/google/android/apps/inputmethod/libs/nga/impl/input/NgaInputManager;->o:Z

    .line 40
    .line 41
    sget-object p2, Lkyp;->b:Lkyp;

    .line 42
    .line 43
    invoke-interface {p1, p2}, Litc;->i(Lkyp;)V

    .line 44
    .line 45
    .line 46
    sget-object p1, Labna;->f:Labna;

    .line 47
    .line 48
    iget-object p2, p0, Liqf;->o:Ljava/lang/String;

    .line 49
    .line 50
    invoke-virtual {p0, p1, p2}, Liqf;->i(Labna;Ljava/lang/String;)V

    .line 51
    .line 52
    .line 53
    :cond_2
    return-void
.end method
