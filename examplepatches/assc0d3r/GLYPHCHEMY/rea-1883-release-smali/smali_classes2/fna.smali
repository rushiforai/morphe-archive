.class public final Lfna;
.super Lfmf;
.source "PG"


# static fields
.field public static final i:Lxhg;


# instance fields
.field public j:Lqgi;

.field public final k:Lmtp;

.field public l:Lflz;

.field public m:Lflz;

.field private final n:Lpvz;

.field private final o:Lqxf;

.field private final p:Z


# direct methods
.method static constructor <clinit>()V
    .locals 1

    .line 1
    const-string v0, "com/google/android/apps/inputmethod/libs/agenticdictation/ui/impl/DefaultRamblerUiManager"

    .line 2
    .line 3
    invoke-static {v0}, Lxhg;->i(Ljava/lang/String;)Lxhg;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    sput-object v0, Lfna;->i:Lxhg;

    .line 8
    .line 9
    return-void
.end method

.method public constructor <init>(Loki;Ljava/lang/Runnable;Ljava/util/function/Consumer;Z)V
    .locals 3

    .line 1
    invoke-direct {p0, p1, p2, p3}, Lfmf;-><init>(Loki;Ljava/lang/Runnable;Ljava/util/function/Consumer;)V

    .line 2
    .line 3
    .line 4
    invoke-virtual {p1}, Loki;->A()Lpvz;

    .line 5
    .line 6
    .line 7
    move-result-object p3

    .line 8
    iput-object p3, p0, Lfna;->n:Lpvz;

    .line 9
    .line 10
    invoke-virtual {p1}, Loki;->E()Lqxf;

    .line 11
    .line 12
    .line 13
    move-result-object v0

    .line 14
    iput-object v0, p0, Lfna;->o:Lqxf;

    .line 15
    .line 16
    iput-boolean p4, p0, Lfna;->p:Z

    .line 17
    .line 18
    new-instance p4, Lfmy;

    .line 19
    .line 20
    invoke-direct {p4, p0, p1, p2}, Lfmy;-><init>(Lfna;Loki;Ljava/lang/Runnable;)V

    .line 21
    .line 22
    .line 23
    iput-object p4, p0, Lfna;->k:Lmtp;

    .line 24
    .line 25
    sget-object p1, Lqgi;->a:Lqgi;

    .line 26
    .line 27
    new-instance p2, Lfmz;

    .line 28
    .line 29
    const/4 v0, 0x1

    .line 30
    const/4 v1, 0x0

    .line 31
    invoke-direct {p2, p0, v0, v1}, Lfmz;-><init>(Lfna;I[B)V

    .line 32
    .line 33
    .line 34
    move-object v0, p3

    .line 35
    check-cast v0, Lpwo;

    .line 36
    .line 37
    const v2, 0x7f0b2a43

    .line 38
    .line 39
    .line 40
    invoke-virtual {v0, v1, p1, v2, p2}, Lpwo;->z(Lqge;Lqgi;ILpvv;)Z

    .line 41
    .line 42
    .line 43
    sget-object p1, Lqgi;->d:Lqgi;

    .line 44
    .line 45
    new-instance p2, Lfmz;

    .line 46
    .line 47
    const/4 v0, 0x0

    .line 48
    invoke-direct {p2, p0, v0}, Lfmz;-><init>(Lfna;I)V

    .line 49
    .line 50
    .line 51
    check-cast p3, Lpwo;

    .line 52
    .line 53
    invoke-virtual {p3, v1, p1, v2, p2}, Lpwo;->z(Lqge;Lqgi;ILpvv;)Z

    .line 54
    .line 55
    .line 56
    sget-object p0, Lnqi;->a:Lnqi;

    .line 57
    .line 58
    invoke-virtual {p4, p0}, Lmtp;->d(Ljava/util/concurrent/Executor;)V

    .line 59
    .line 60
    .line 61
    return-void
.end method

.method public static g()Lqgi;
    .locals 1

    .line 1
    invoke-static {}, Lmtq;->y()Z

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    if-eqz v0, :cond_0

    .line 6
    .line 7
    sget-object v0, Lqgi;->a:Lqgi;

    .line 8
    .line 9
    goto :goto_0

    .line 10
    :cond_0
    sget-object v0, Lqgi;->d:Lqgi;

    .line 11
    .line 12
    :goto_0
    return-object v0
.end method


# virtual methods
.method public final a()Lflz;
    .locals 10

    .line 1
    iget-object v0, p0, Lfna;->j:Lqgi;

    .line 2
    .line 3
    if-nez v0, :cond_0

    .line 4
    .line 5
    invoke-static {}, Lfna;->g()Lqgi;

    .line 6
    .line 7
    .line 8
    move-result-object v0

    .line 9
    iput-object v0, p0, Lfna;->j:Lqgi;

    .line 10
    .line 11
    :cond_0
    sget-object v1, Lqgi;->d:Lqgi;

    .line 12
    .line 13
    iget-object v2, p0, Lfna;->h:Loki;

    .line 14
    .line 15
    if-ne v0, v1, :cond_3

    .line 16
    .line 17
    invoke-virtual {v2}, Loki;->j()Landroid/content/Context;

    .line 18
    .line 19
    .line 20
    move-result-object v0

    .line 21
    iget-object v1, p0, Lfna;->m:Lflz;

    .line 22
    .line 23
    if-nez v1, :cond_2

    .line 24
    .line 25
    sget-object v1, Lmsb;->n:Lomh;

    .line 26
    .line 27
    invoke-interface {v1}, Lomh;->g()Ljava/lang/Object;

    .line 28
    .line 29
    .line 30
    move-result-object v1

    .line 31
    check-cast v1, Ljava/lang/Boolean;

    .line 32
    .line 33
    invoke-virtual {v1}, Ljava/lang/Boolean;->booleanValue()Z

    .line 34
    .line 35
    .line 36
    move-result v1

    .line 37
    if-eqz v1, :cond_1

    .line 38
    .line 39
    new-instance v3, Lfni;

    .line 40
    .line 41
    invoke-virtual {v0}, Landroid/content/Context;->getApplicationContext()Landroid/content/Context;

    .line 42
    .line 43
    .line 44
    move-result-object v4

    .line 45
    iget-object v5, p0, Lfna;->n:Lpvz;

    .line 46
    .line 47
    iget-object v6, p0, Lfna;->o:Lqxf;

    .line 48
    .line 49
    iget-object v7, p0, Lfna;->c:Ljava/lang/Runnable;

    .line 50
    .line 51
    iget-object v8, p0, Lfna;->d:Ljava/util/function/Consumer;

    .line 52
    .line 53
    invoke-static {v2}, Lpjh;->H(Loki;)Lpfg;

    .line 54
    .line 55
    .line 56
    move-result-object v9

    .line 57
    invoke-direct/range {v3 .. v9}, Lfni;-><init>(Landroid/content/Context;Lpvz;Lqxf;Ljava/lang/Runnable;Ljava/util/function/Consumer;Lpfg;)V

    .line 58
    .line 59
    .line 60
    goto :goto_0

    .line 61
    :cond_1
    new-instance v3, Lfnj;

    .line 62
    .line 63
    invoke-virtual {v0}, Landroid/content/Context;->getApplicationContext()Landroid/content/Context;

    .line 64
    .line 65
    .line 66
    move-result-object v1

    .line 67
    iget-object v2, p0, Lfna;->n:Lpvz;

    .line 68
    .line 69
    iget-object v4, p0, Lfna;->c:Ljava/lang/Runnable;

    .line 70
    .line 71
    iget-object v5, p0, Lfna;->d:Ljava/util/function/Consumer;

    .line 72
    .line 73
    invoke-direct {v3, v1, v2, v4, v5}, Lfnj;-><init>(Landroid/content/Context;Lpvz;Ljava/lang/Runnable;Ljava/util/function/Consumer;)V

    .line 74
    .line 75
    .line 76
    :goto_0
    iput-object v3, p0, Lfna;->m:Lflz;

    .line 77
    .line 78
    :cond_2
    iget-object v1, p0, Lfna;->m:Lflz;

    .line 79
    .line 80
    invoke-interface {v1, v0}, Lflz;->m(Landroid/content/Context;)V

    .line 81
    .line 82
    .line 83
    iget-object p0, p0, Lfna;->m:Lflz;

    .line 84
    .line 85
    goto :goto_1

    .line 86
    :cond_3
    invoke-virtual {v2}, Loki;->j()Landroid/content/Context;

    .line 87
    .line 88
    .line 89
    move-result-object v0

    .line 90
    iget-object v1, p0, Lfna;->l:Lflz;

    .line 91
    .line 92
    if-nez v1, :cond_4

    .line 93
    .line 94
    new-instance v1, Lfnm;

    .line 95
    .line 96
    invoke-virtual {v0}, Landroid/content/Context;->getApplicationContext()Landroid/content/Context;

    .line 97
    .line 98
    .line 99
    move-result-object v2

    .line 100
    iget-object v3, p0, Lfna;->n:Lpvz;

    .line 101
    .line 102
    iget-object v4, p0, Lfna;->c:Ljava/lang/Runnable;

    .line 103
    .line 104
    iget-object v5, p0, Lfna;->d:Ljava/util/function/Consumer;

    .line 105
    .line 106
    iget-boolean v6, p0, Lfna;->p:Z

    .line 107
    .line 108
    invoke-direct/range {v1 .. v6}, Lfnm;-><init>(Landroid/content/Context;Lpvz;Ljava/lang/Runnable;Ljava/util/function/Consumer;Z)V

    .line 109
    .line 110
    .line 111
    iput-object v1, p0, Lfna;->l:Lflz;

    .line 112
    .line 113
    :cond_4
    iget-object v1, p0, Lfna;->l:Lflz;

    .line 114
    .line 115
    invoke-interface {v1, v0}, Lflz;->m(Landroid/content/Context;)V

    .line 116
    .line 117
    .line 118
    iget-object p0, p0, Lfna;->l:Lflz;

    .line 119
    .line 120
    :goto_1
    return-object p0
.end method

.method public final c()V
    .locals 3

    .line 1
    invoke-static {}, Lfna;->g()Lqgi;

    .line 2
    .line 3
    .line 4
    move-result-object v0

    .line 5
    iput-object v0, p0, Lfna;->j:Lqgi;

    .line 6
    .line 7
    sget-object v1, Lqgi;->d:Lqgi;

    .line 8
    .line 9
    if-ne v0, v1, :cond_3

    .line 10
    .line 11
    sget-object v0, Lndf;->a:Lomh;

    .line 12
    .line 13
    invoke-interface {v0}, Lomh;->g()Ljava/lang/Object;

    .line 14
    .line 15
    .line 16
    move-result-object v0

    .line 17
    check-cast v0, Ljava/lang/Boolean;

    .line 18
    .line 19
    invoke-virtual {v0}, Ljava/lang/Boolean;->booleanValue()Z

    .line 20
    .line 21
    .line 22
    move-result v0

    .line 23
    if-eqz v0, :cond_0

    .line 24
    .line 25
    iget-object v0, p0, Lfna;->h:Loki;

    .line 26
    .line 27
    invoke-virtual {v0}, Loki;->j()Landroid/content/Context;

    .line 28
    .line 29
    .line 30
    invoke-static {}, Lndi;->c()Z

    .line 31
    .line 32
    .line 33
    move-result v0

    .line 34
    if-eqz v0, :cond_0

    .line 35
    .line 36
    invoke-static {}, Lmtq;->u()Z

    .line 37
    .line 38
    .line 39
    move-result v0

    .line 40
    if-nez v0, :cond_1

    .line 41
    .line 42
    invoke-static {}, Lmtq;->m()V

    .line 43
    .line 44
    .line 45
    goto :goto_0

    .line 46
    :cond_0
    invoke-static {}, Lmtq;->B()Z

    .line 47
    .line 48
    .line 49
    move-result v0

    .line 50
    if-nez v0, :cond_1

    .line 51
    .line 52
    invoke-static {}, Lmtq;->p()V

    .line 53
    .line 54
    .line 55
    :cond_1
    :goto_0
    sget-object v0, Lmsb;->n:Lomh;

    .line 56
    .line 57
    invoke-interface {v0}, Lomh;->g()Ljava/lang/Object;

    .line 58
    .line 59
    .line 60
    move-result-object v0

    .line 61
    check-cast v0, Ljava/lang/Boolean;

    .line 62
    .line 63
    invoke-virtual {v0}, Ljava/lang/Boolean;->booleanValue()Z

    .line 64
    .line 65
    .line 66
    move-result v0

    .line 67
    iget-object v1, p0, Lfna;->m:Lflz;

    .line 68
    .line 69
    const/4 v2, 0x0

    .line 70
    if-eqz v0, :cond_2

    .line 71
    .line 72
    instance-of v0, v1, Lfnj;

    .line 73
    .line 74
    if-eqz v0, :cond_3

    .line 75
    .line 76
    invoke-interface {v1}, Lflz;->a()V

    .line 77
    .line 78
    .line 79
    iput-object v2, p0, Lfna;->m:Lflz;

    .line 80
    .line 81
    goto :goto_1

    .line 82
    :cond_2
    instance-of v0, v1, Lfni;

    .line 83
    .line 84
    if-eqz v0, :cond_3

    .line 85
    .line 86
    invoke-interface {v1}, Lflz;->a()V

    .line 87
    .line 88
    .line 89
    iput-object v2, p0, Lfna;->m:Lflz;

    .line 90
    .line 91
    :cond_3
    :goto_1
    invoke-virtual {p0}, Lfna;->a()Lflz;

    .line 92
    .line 93
    .line 94
    move-result-object v0

    .line 95
    iget-object p0, p0, Lfna;->f:Lfmg;

    .line 96
    .line 97
    invoke-static {p0}, Lfna;->f(Lfmg;)Z

    .line 98
    .line 99
    .line 100
    move-result p0

    .line 101
    invoke-interface {v0, p0}, Lflz;->k(Z)V

    .line 102
    .line 103
    .line 104
    invoke-interface {v0}, Lflz;->o()V

    .line 105
    .line 106
    .line 107
    return-void
.end method
