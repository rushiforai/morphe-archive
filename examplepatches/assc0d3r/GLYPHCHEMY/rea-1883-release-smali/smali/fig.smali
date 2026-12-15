.class final Lfig;
.super Lmvt;
.source "PG"


# instance fields
.field private a:Lqzm;

.field private b:Lomf;

.field private c:Lqzl;


# direct methods
.method public constructor <init>()V
    .locals 0

    .line 1
    invoke-direct {p0}, Lmvt;-><init>()V

    .line 2
    .line 3
    .line 4
    return-void
.end method


# virtual methods
.method protected final a(Landroid/content/Context;)Lmvh;
    .locals 5

    .line 1
    const p0, 0x7f1404a8

    .line 2
    .line 3
    .line 4
    invoke-virtual {p1, p0}, Landroid/content/Context;->getString(I)Ljava/lang/String;

    .line 5
    .line 6
    .line 7
    move-result-object p0

    .line 8
    invoke-static {}, Lmvd;->c()Lmuy;

    .line 9
    .line 10
    .line 11
    move-result-object p1

    .line 12
    invoke-virtual {p1, p0}, Lmuy;->l(Ljava/lang/String;)V

    .line 13
    .line 14
    .line 15
    const v0, 0x7f080500

    .line 16
    .line 17
    .line 18
    invoke-virtual {p1, v0}, Lmuy;->i(I)V

    .line 19
    .line 20
    .line 21
    const v0, 0x7f140577

    .line 22
    .line 23
    .line 24
    invoke-virtual {p1, v0}, Lmuy;->j(I)V

    .line 25
    .line 26
    .line 27
    invoke-virtual {p1}, Lmuy;->n()V

    .line 28
    .line 29
    .line 30
    sget-object v0, Lmsa;->c:Lmsa;

    .line 31
    .line 32
    sget-object v1, Lmsa;->d:Lmsa;

    .line 33
    .line 34
    sget-object v2, Lmsa;->b:Lmsa;

    .line 35
    .line 36
    sget-object v3, Lmsa;->a:Lmsa;

    .line 37
    .line 38
    sget-object v4, Lmsa;->f:Lmsa;

    .line 39
    .line 40
    invoke-static {v0, v1, v2, v3, v4}, Lxaf;->t(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;)Lxaf;

    .line 41
    .line 42
    .line 43
    move-result-object v0

    .line 44
    const-string v1, "widget_modes"

    .line 45
    .line 46
    invoke-virtual {p1, v1, v0}, Lmuy;->c(Ljava/lang/String;Ljava/lang/Object;)V

    .line 47
    .line 48
    .line 49
    new-instance v0, Laww;

    .line 50
    .line 51
    const/4 v1, 0x4

    .line 52
    invoke-direct {v0, v1}, Laww;-><init>(I)V

    .line 53
    .line 54
    .line 55
    invoke-virtual {p1, v0}, Lmuy;->q(Ljava/lang/Runnable;)V

    .line 56
    .line 57
    .line 58
    invoke-virtual {p1}, Lmuy;->a()Lmvd;

    .line 59
    .line 60
    .line 61
    move-result-object p1

    .line 62
    new-instance v0, Lmvh;

    .line 63
    .line 64
    invoke-static {}, Lndi;->c()Z

    .line 65
    .line 66
    .line 67
    move-result v1

    .line 68
    const/4 v2, 0x2

    .line 69
    const/4 v3, 0x1

    .line 70
    const/4 v4, 0x0

    .line 71
    if-eqz v1, :cond_0

    .line 72
    .line 73
    new-array v1, v2, [I

    .line 74
    .line 75
    aput v4, v1, v4

    .line 76
    .line 77
    const v4, 0x7f0b2a6b

    .line 78
    .line 79
    .line 80
    aput v4, v1, v3

    .line 81
    .line 82
    goto :goto_0

    .line 83
    :cond_0
    new-array v1, v3, [I

    .line 84
    .line 85
    aput v4, v1, v4

    .line 86
    .line 87
    :goto_0
    new-instance v3, Llhc;

    .line 88
    .line 89
    const/4 v4, 0x0

    .line 90
    invoke-direct {v3, v4}, Llhc;-><init>([B)V

    .line 91
    .line 92
    .line 93
    invoke-virtual {v3, v2, p1}, Llhc;->i(ILmvd;)V

    .line 94
    .line 95
    .line 96
    invoke-direct {v0, v1, p0, v3}, Lmvh;-><init>([ILjava/lang/String;Llhc;)V

    .line 97
    .line 98
    .line 99
    return-object v0
.end method

.method protected final b(Landroid/content/Context;)Z
    .locals 0

    .line 1
    sget-object p0, Lndf;->a:Lomh;

    .line 2
    .line 3
    invoke-interface {p0}, Lomh;->g()Ljava/lang/Object;

    .line 4
    .line 5
    .line 6
    move-result-object p0

    .line 7
    check-cast p0, Ljava/lang/Boolean;

    .line 8
    .line 9
    invoke-virtual {p0}, Ljava/lang/Boolean;->booleanValue()Z

    .line 10
    .line 11
    .line 12
    move-result p0

    .line 13
    if-eqz p0, :cond_0

    .line 14
    .line 15
    invoke-static {p1}, Lndi;->a(Landroid/content/Context;)Z

    .line 16
    .line 17
    .line 18
    move-result p0

    .line 19
    if-eqz p0, :cond_0

    .line 20
    .line 21
    sget-object p0, Lndf;->aB:Lomh;

    .line 22
    .line 23
    invoke-interface {p0}, Lomh;->g()Ljava/lang/Object;

    .line 24
    .line 25
    .line 26
    move-result-object p0

    .line 27
    check-cast p0, Ljava/lang/Boolean;

    .line 28
    .line 29
    invoke-virtual {p0}, Ljava/lang/Boolean;->booleanValue()Z

    .line 30
    .line 31
    .line 32
    move-result p0

    .line 33
    if-nez p0, :cond_0

    .line 34
    .line 35
    const/4 p0, 0x1

    .line 36
    goto :goto_0

    .line 37
    :cond_0
    const/4 p0, 0x0

    .line 38
    :goto_0
    return p0
.end method

.method protected final c()Z
    .locals 0

    .line 1
    const/4 p0, 0x1

    .line 2
    return p0
.end method

.method public final gb(Landroid/content/Context;Lqkv;)V
    .locals 1

    .line 1
    const-string v0, "AgenticDictationFeedbackAccessPointProvider$AgenticDictationFeedbackAccessPointProviderModule.onCreate"

    .line 2
    .line 3
    invoke-static {v0}, Landroid/os/Trace;->beginSection(Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    :try_start_0
    invoke-super {p0, p1, p2}, Lmvt;->gb(Landroid/content/Context;Lqkv;)V

    .line 7
    .line 8
    .line 9
    invoke-static {p1}, Lqzm;->I(Landroid/content/Context;)Lqzm;

    .line 10
    .line 11
    .line 12
    move-result-object p1

    .line 13
    iput-object p1, p0, Lfig;->a:Lqzm;

    .line 14
    .line 15
    new-instance p2, Lfie;

    .line 16
    .line 17
    invoke-direct {p2, p0}, Lfie;-><init>(Lfig;)V

    .line 18
    .line 19
    .line 20
    iput-object p2, p0, Lfig;->b:Lomf;

    .line 21
    .line 22
    sget-object p2, Lndf;->d:Lomh;

    .line 23
    .line 24
    iget-object v0, p0, Lfig;->b:Lomf;

    .line 25
    .line 26
    invoke-interface {p2, v0}, Lomh;->i(Lomf;)V

    .line 27
    .line 28
    .line 29
    new-instance p2, Lfif;

    .line 30
    .line 31
    invoke-direct {p2, p0}, Lfif;-><init>(Lfig;)V

    .line 32
    .line 33
    .line 34
    iput-object p2, p0, Lfig;->c:Lqzl;

    .line 35
    .line 36
    const p0, 0x7f140957

    .line 37
    .line 38
    .line 39
    invoke-virtual {p1, p2, p0}, Lqzm;->Z(Lqzl;I)V
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 40
    .line 41
    .line 42
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 43
    .line 44
    .line 45
    return-void

    .line 46
    :catchall_0
    move-exception p0

    .line 47
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 48
    .line 49
    .line 50
    throw p0
.end method

.method public final gc()V
    .locals 4

    .line 1
    const-string v0, "AgenticDictationFeedbackAccessPointProvider$AgenticDictationFeedbackAccessPointProviderModule.onDestroy"

    .line 2
    .line 3
    invoke-static {v0}, Landroid/os/Trace;->beginSection(Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    :try_start_0
    iget-object v0, p0, Lfig;->b:Lomf;

    .line 7
    .line 8
    const/4 v1, 0x0

    .line 9
    if-eqz v0, :cond_0

    .line 10
    .line 11
    sget-object v0, Lndf;->d:Lomh;

    .line 12
    .line 13
    iget-object v2, p0, Lfig;->b:Lomf;

    .line 14
    .line 15
    invoke-interface {v0, v2}, Lomh;->k(Lomf;)V

    .line 16
    .line 17
    .line 18
    iput-object v1, p0, Lfig;->b:Lomf;

    .line 19
    .line 20
    :cond_0
    iget-object v0, p0, Lfig;->a:Lqzm;

    .line 21
    .line 22
    if-eqz v0, :cond_1

    .line 23
    .line 24
    iget-object v2, p0, Lfig;->c:Lqzl;

    .line 25
    .line 26
    if-eqz v2, :cond_1

    .line 27
    .line 28
    const v3, 0x7f140957

    .line 29
    .line 30
    .line 31
    invoke-virtual {v0, v2, v3}, Lqzm;->ah(Lqzl;I)V

    .line 32
    .line 33
    .line 34
    :cond_1
    iput-object v1, p0, Lfig;->c:Lqzl;

    .line 35
    .line 36
    iput-object v1, p0, Lfig;->a:Lqzm;

    .line 37
    .line 38
    invoke-super {p0}, Lmvt;->gc()V
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 39
    .line 40
    .line 41
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 42
    .line 43
    .line 44
    return-void

    .line 45
    :catchall_0
    move-exception p0

    .line 46
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 47
    .line 48
    .line 49
    throw p0
.end method
