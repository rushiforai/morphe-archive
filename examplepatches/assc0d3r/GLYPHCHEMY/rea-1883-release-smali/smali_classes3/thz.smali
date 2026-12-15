.class public final Lthz;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Ltff;


# static fields
.field public static final a:Lxhg;


# instance fields
.field public final b:Ljava/util/concurrent/atomic/AtomicBoolean;

.field public final c:Ltic;

.field public final d:Ljava/lang/String;

.field public final e:Ljava/util/concurrent/Executor;

.field public final f:Ltil;

.field public final g:Ltip;

.field public final h:Labso;

.field public final i:Z

.field public final j:Lacjv;

.field private final k:Ltea;

.field private final l:Lesx;

.field private final m:Ltli;

.field private final n:Lkyd;


# direct methods
.method static constructor <clinit>()V
    .locals 1

    .line 1
    const-string v0, "com/google/android/libraries/inputmethod/voice/smartdictation/service/sbg/SbgAsrClient"

    .line 2
    .line 3
    invoke-static {v0}, Lxhg;->i(Ljava/lang/String;)Lxhg;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    sput-object v0, Lthz;->a:Lxhg;

    .line 8
    .line 9
    return-void
.end method

.method public constructor <init>(Ljava/lang/String;Lesx;Ljava/util/Locale;Lacjv;Ltli;Lkyd;Ltea;Lucg;Ltil;Ltip;Labso;Ltjc;Lycf;)V
    .locals 2

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    new-instance v0, Ljava/util/concurrent/atomic/AtomicBoolean;

    const/4 v1, 0x1

    invoke-direct {v0, v1}, Ljava/util/concurrent/atomic/AtomicBoolean;-><init>(Z)V

    iput-object v0, p0, Lthz;->b:Ljava/util/concurrent/atomic/AtomicBoolean;

    iput-object p2, p0, Lthz;->l:Lesx;

    iput-object p4, p0, Lthz;->j:Lacjv;

    iput-object p7, p0, Lthz;->k:Ltea;

    .line 2
    invoke-virtual {p8, p2, p3}, Lucg;->A(Lesx;Ljava/util/Locale;)Ltic;

    move-result-object p2

    iput-object p2, p0, Lthz;->c:Ltic;

    iput-object p1, p0, Lthz;->d:Ljava/lang/String;

    iput-object p9, p0, Lthz;->f:Ltil;

    iput-object p10, p0, Lthz;->g:Ltip;

    iput-object p11, p0, Lthz;->h:Labso;

    iput-object p5, p0, Lthz;->m:Ltli;

    iput-object p6, p0, Lthz;->n:Lkyd;

    .line 3
    new-instance p1, Lycn;

    invoke-direct {p1, p13}, Lycn;-><init>(Ljava/util/concurrent/Executor;)V

    iput-object p1, p0, Lthz;->e:Ljava/util/concurrent/Executor;

    .line 4
    invoke-virtual {p12}, Ltjc;->f()Z

    move-result p1

    iput-boolean p1, p0, Lthz;->i:Z

    return-void
.end method


# virtual methods
.method public final a()Ljava/lang/String;
    .locals 1

    .line 1
    iget-object p0, p0, Lthz;->d:Ljava/lang/String;

    .line 2
    .line 3
    const-string v0, "SbgAsrClient, id = "

    .line 4
    .line 5
    invoke-static {p0}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 6
    .line 7
    .line 8
    move-result-object p0

    .line 9
    invoke-virtual {v0, p0}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 10
    .line 11
    .line 12
    move-result-object p0

    .line 13
    return-object p0
.end method

.method public final b(Lvgi;)V
    .locals 2

    .line 1
    new-instance v0, Ltft;

    .line 2
    .line 3
    const/16 v1, 0xe

    .line 4
    .line 5
    invoke-direct {v0, p0, p1, v1}, Ltft;-><init>(Ljava/lang/Object;Ljava/lang/Object;I)V

    .line 6
    .line 7
    .line 8
    iget-object p0, p0, Lthz;->e:Ljava/util/concurrent/Executor;

    .line 9
    .line 10
    invoke-interface {p0, v0}, Ljava/util/concurrent/Executor;->execute(Ljava/lang/Runnable;)V

    .line 11
    .line 12
    .line 13
    return-void
.end method

.method public final c()V
    .locals 2

    .line 1
    new-instance v0, Ltfh;

    .line 2
    .line 3
    const/4 v1, 0x6

    .line 4
    invoke-direct {v0, p0, v1}, Ltfh;-><init>(Ljava/lang/Object;I)V

    .line 5
    .line 6
    .line 7
    iget-object p0, p0, Lthz;->e:Ljava/util/concurrent/Executor;

    .line 8
    .line 9
    invoke-interface {p0, v0}, Ljava/util/concurrent/Executor;->execute(Ljava/lang/Runnable;)V

    .line 10
    .line 11
    .line 12
    return-void
.end method

.method public final d(Lspt;)V
    .locals 3

    .line 1
    new-instance v0, Ltft;

    .line 2
    .line 3
    const/16 v1, 0xd

    .line 4
    .line 5
    const/4 v2, 0x0

    .line 6
    invoke-direct {v0, p0, p1, v1, v2}, Ltft;-><init>(Ljava/lang/Object;Ljava/lang/Object;I[B)V

    .line 7
    .line 8
    .line 9
    iget-object p0, p0, Lthz;->e:Ljava/util/concurrent/Executor;

    .line 10
    .line 11
    invoke-interface {p0, v0}, Ljava/util/concurrent/Executor;->execute(Ljava/lang/Runnable;)V

    .line 12
    .line 13
    .line 14
    return-void
.end method

.method public final e()V
    .locals 9

    .line 1
    sget-object v0, Ltil;->a:Lxhg;

    .line 2
    .line 3
    invoke-virtual {v0}, Lxgw;->b()Lxhu;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    check-cast v0, Lxhd;

    .line 8
    .line 9
    const/16 v1, 0x1bc

    .line 10
    .line 11
    const-string v2, "SbgAsrRunner.java"

    .line 12
    .line 13
    const-string v3, "com/google/android/libraries/inputmethod/voice/smartdictation/service/sbg/SbgAsrRunner"

    .line 14
    .line 15
    const-string v4, "startAsrSession"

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
    iget-object v3, p0, Lthz;->d:Ljava/lang/String;

    .line 24
    .line 25
    const-string v1, "#startAsrSession(), id = %s  [SD]"

    .line 26
    .line 27
    invoke-interface {v0, v1, v3}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 28
    .line 29
    .line 30
    iget-object v2, p0, Lthz;->f:Ltil;

    .line 31
    .line 32
    iget-object v0, v2, Ltil;->B:Ljava/util/concurrent/atomic/AtomicReference;

    .line 33
    .line 34
    invoke-virtual {v0}, Ljava/util/concurrent/atomic/AtomicReference;->get()Ljava/lang/Object;

    .line 35
    .line 36
    .line 37
    move-result-object v1

    .line 38
    check-cast v1, Ljava/lang/String;

    .line 39
    .line 40
    iget-object v4, v2, Ltil;->C:Ljava/util/concurrent/atomic/AtomicReference;

    .line 41
    .line 42
    invoke-virtual {v4}, Ljava/util/concurrent/atomic/AtomicReference;->get()Ljava/lang/Object;

    .line 43
    .line 44
    .line 45
    move-result-object v4

    .line 46
    invoke-virtual {v1, v4}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 47
    .line 48
    .line 49
    move-result v1

    .line 50
    if-nez v1, :cond_0

    .line 51
    .line 52
    invoke-virtual {v0}, Ljava/util/concurrent/atomic/AtomicReference;->get()Ljava/lang/Object;

    .line 53
    .line 54
    .line 55
    move-result-object v0

    .line 56
    check-cast v0, Ljava/lang/String;

    .line 57
    .line 58
    invoke-virtual {v2, v0}, Ltil;->d(Ljava/lang/String;)V

    .line 59
    .line 60
    .line 61
    :cond_0
    iget-object v4, p0, Lthz;->n:Lkyd;

    .line 62
    .line 63
    iget-object v5, p0, Lthz;->m:Ltli;

    .line 64
    .line 65
    iget-object v8, p0, Lthz;->l:Lesx;

    .line 66
    .line 67
    iget-object v6, p0, Lthz;->j:Lacjv;

    .line 68
    .line 69
    iget-object v7, p0, Lthz;->c:Ltic;

    .line 70
    .line 71
    iget-object v0, v2, Ltil;->e:Lybg;

    .line 72
    .line 73
    new-instance v1, Ltie;

    .line 74
    .line 75
    invoke-direct/range {v1 .. v8}, Ltie;-><init>(Ltil;Ljava/lang/String;Lkyd;Ltli;Lacjv;Ltic;Lesx;)V

    .line 76
    .line 77
    .line 78
    iget-object v2, v2, Ltil;->r:Lyce;

    .line 79
    .line 80
    invoke-virtual {v0, v1, v2}, Lybg;->b(Lyag;Ljava/util/concurrent/Executor;)Lycb;

    .line 81
    .line 82
    .line 83
    move-result-object v0

    .line 84
    const/4 v1, 0x0

    .line 85
    new-array v1, v1, [Ljava/lang/Object;

    .line 86
    .line 87
    const-string v2, "#startAsrSession failed [SD]"

    .line 88
    .line 89
    invoke-static {v0, v2, v1}, Ltjs;->k(Lycb;Ljava/lang/String;[Ljava/lang/Object;)V

    .line 90
    .line 91
    .line 92
    iget-object p0, p0, Lthz;->k:Ltea;

    .line 93
    .line 94
    invoke-interface {p0, v4}, Ltea;->H(Lkyd;)V

    .line 95
    .line 96
    .line 97
    return-void
.end method

.method public final toString()Ljava/lang/String;
    .locals 1

    .line 1
    iget-object p0, p0, Lthz;->d:Ljava/lang/String;

    .line 2
    .line 3
    const-string v0, "SbgAsrClient"

    .line 4
    .line 5
    invoke-static {p0}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 6
    .line 7
    .line 8
    move-result-object p0

    .line 9
    invoke-virtual {v0, p0}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 10
    .line 11
    .line 12
    move-result-object p0

    .line 13
    return-object p0
.end method
