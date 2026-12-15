.class public final Lkea;
.super Lmvt;
.source "PG"


# instance fields
.field private a:Lqzm;

.field private b:Ljava/lang/String;

.field private c:Lqzl;

.field private f:Lomj;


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

.method private static d(Ljava/lang/String;)Lmuy;
    .locals 5

    .line 1
    invoke-static {}, Lmvd;->c()Lmuy;

    .line 2
    .line 3
    .line 4
    move-result-object v0

    .line 5
    invoke-virtual {v0, p0}, Lmuy;->l(Ljava/lang/String;)V

    .line 6
    .line 7
    .line 8
    const p0, 0x7f080576

    .line 9
    .line 10
    .line 11
    invoke-virtual {v0, p0}, Lmuy;->i(I)V

    .line 12
    .line 13
    .line 14
    const p0, 0x7f14064e

    .line 15
    .line 16
    .line 17
    invoke-virtual {v0, p0}, Lmuy;->j(I)V

    .line 18
    .line 19
    .line 20
    invoke-virtual {v0, p0}, Lmuy;->h(I)V

    .line 21
    .line 22
    .line 23
    invoke-virtual {v0}, Lmuy;->n()V

    .line 24
    .line 25
    .line 26
    sget-object p0, Lmsa;->c:Lmsa;

    .line 27
    .line 28
    sget-object v1, Lmsa;->d:Lmsa;

    .line 29
    .line 30
    sget-object v2, Lmsa;->b:Lmsa;

    .line 31
    .line 32
    sget-object v3, Lmsa;->a:Lmsa;

    .line 33
    .line 34
    sget-object v4, Lmsa;->f:Lmsa;

    .line 35
    .line 36
    invoke-static {p0, v1, v2, v3, v4}, Lxaf;->t(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;)Lxaf;

    .line 37
    .line 38
    .line 39
    move-result-object p0

    .line 40
    const-string v1, "widget_modes"

    .line 41
    .line 42
    invoke-virtual {v0, v1, p0}, Lmuy;->c(Ljava/lang/String;Ljava/lang/Object;)V

    .line 43
    .line 44
    .line 45
    return-object v0
.end method


# virtual methods
.method protected final a(Landroid/content/Context;)Lmvh;
    .locals 6

    .line 1
    const p0, 0x7f1404a2

    .line 2
    .line 3
    .line 4
    invoke-virtual {p1, p0}, Landroid/content/Context;->getString(I)Ljava/lang/String;

    .line 5
    .line 6
    .line 7
    move-result-object p0

    .line 8
    sget-object v0, Lihw;->bS:Lomh;

    .line 9
    .line 10
    invoke-interface {v0}, Lomh;->g()Ljava/lang/Object;

    .line 11
    .line 12
    .line 13
    move-result-object v0

    .line 14
    check-cast v0, Ljava/lang/Boolean;

    .line 15
    .line 16
    invoke-virtual {v0}, Ljava/lang/Boolean;->booleanValue()Z

    .line 17
    .line 18
    .line 19
    move-result v0

    .line 20
    const/4 v1, 0x0

    .line 21
    const/4 v2, 0x0

    .line 22
    if-nez v0, :cond_1

    .line 23
    .line 24
    sget-object v0, Lndf;->aB:Lomh;

    .line 25
    .line 26
    invoke-interface {v0}, Lomh;->g()Ljava/lang/Object;

    .line 27
    .line 28
    .line 29
    move-result-object v0

    .line 30
    check-cast v0, Ljava/lang/Boolean;

    .line 31
    .line 32
    invoke-virtual {v0}, Ljava/lang/Boolean;->booleanValue()Z

    .line 33
    .line 34
    .line 35
    move-result v0

    .line 36
    if-eqz v0, :cond_0

    .line 37
    .line 38
    sget-object v0, Lndf;->a:Lomh;

    .line 39
    .line 40
    invoke-interface {v0}, Lomh;->g()Ljava/lang/Object;

    .line 41
    .line 42
    .line 43
    move-result-object v0

    .line 44
    check-cast v0, Ljava/lang/Boolean;

    .line 45
    .line 46
    invoke-virtual {v0}, Ljava/lang/Boolean;->booleanValue()Z

    .line 47
    .line 48
    .line 49
    move-result v0

    .line 50
    if-eqz v0, :cond_0

    .line 51
    .line 52
    invoke-static {p1}, Lndi;->a(Landroid/content/Context;)Z

    .line 53
    .line 54
    .line 55
    move-result v0

    .line 56
    if-nez v0, :cond_1

    .line 57
    .line 58
    :cond_0
    new-instance p1, Lmvh;

    .line 59
    .line 60
    new-array v0, v1, [I

    .line 61
    .line 62
    new-instance v1, Llhc;

    .line 63
    .line 64
    invoke-direct {v1, v2}, Llhc;-><init>([B)V

    .line 65
    .line 66
    .line 67
    invoke-direct {p1, v0, p0, v1}, Lmvh;-><init>([ILjava/lang/String;Llhc;)V

    .line 68
    .line 69
    .line 70
    goto :goto_0

    .line 71
    :cond_1
    invoke-static {p0}, Lkea;->d(Ljava/lang/String;)Lmuy;

    .line 72
    .line 73
    .line 74
    move-result-object v0

    .line 75
    new-instance v3, Lkai;

    .line 76
    .line 77
    const/16 v4, 0x14

    .line 78
    .line 79
    invoke-direct {v3, p1, v4}, Lkai;-><init>(Ljava/lang/Object;I)V

    .line 80
    .line 81
    .line 82
    invoke-virtual {v0, v3}, Lmuy;->q(Ljava/lang/Runnable;)V

    .line 83
    .line 84
    .line 85
    invoke-virtual {v0}, Lmuy;->a()Lmvd;

    .line 86
    .line 87
    .line 88
    move-result-object p1

    .line 89
    invoke-static {p0}, Lkea;->d(Ljava/lang/String;)Lmuy;

    .line 90
    .line 91
    .line 92
    move-result-object v0

    .line 93
    const-string v3, "disabled"

    .line 94
    .line 95
    sget-object v4, Ljava/lang/Boolean;->TRUE:Ljava/lang/Boolean;

    .line 96
    .line 97
    invoke-virtual {v0, v3, v4}, Lmuy;->c(Ljava/lang/String;Ljava/lang/Object;)V

    .line 98
    .line 99
    .line 100
    const/16 v3, -0x275b

    .line 101
    .line 102
    const v4, 0x7f1403c8

    .line 103
    .line 104
    .line 105
    invoke-static {v4}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 106
    .line 107
    .line 108
    move-result-object v5

    .line 109
    invoke-virtual {v0, v3, v5}, Lmuy;->p(ILjava/lang/Object;)V

    .line 110
    .line 111
    .line 112
    invoke-virtual {v0, v4}, Lmuy;->g(I)V

    .line 113
    .line 114
    .line 115
    invoke-virtual {v0}, Lmuy;->a()Lmvd;

    .line 116
    .line 117
    .line 118
    move-result-object v0

    .line 119
    new-instance v3, Llhc;

    .line 120
    .line 121
    invoke-direct {v3, v2}, Llhc;-><init>([B)V

    .line 122
    .line 123
    .line 124
    const/4 v2, 0x2

    .line 125
    invoke-virtual {v3, v2, p1}, Llhc;->i(ILmvd;)V

    .line 126
    .line 127
    .line 128
    const/4 p1, 0x4

    .line 129
    invoke-virtual {v3, p1, v0}, Llhc;->i(ILmvd;)V

    .line 130
    .line 131
    .line 132
    new-instance p1, Lmvh;

    .line 133
    .line 134
    const v0, 0x7f0b2a6b

    .line 135
    .line 136
    .line 137
    filled-new-array {v1, v0}, [I

    .line 138
    .line 139
    .line 140
    move-result-object v0

    .line 141
    invoke-direct {p1, v0, p0, v3}, Lmvh;-><init>([ILjava/lang/String;Llhc;)V

    .line 142
    .line 143
    .line 144
    :goto_0
    return-object p1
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
    const-string v0, "QualityBugReportAccessPointProviderModuleProvider$QualityBugReportAccessPointProviderModule.onCreate"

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
    move-result-object p2

    .line 13
    iput-object p2, p0, Lkea;->a:Lqzm;

    .line 14
    .line 15
    sget v0, Lndi;->a:I

    .line 16
    .line 17
    const v0, 0x7f140956

    .line 18
    .line 19
    .line 20
    invoke-virtual {p1, v0}, Landroid/content/Context;->getString(I)Ljava/lang/String;

    .line 21
    .line 22
    .line 23
    move-result-object p1

    .line 24
    iput-object p1, p0, Lkea;->b:Ljava/lang/String;

    .line 25
    .line 26
    new-instance v0, Lkdy;

    .line 27
    .line 28
    invoke-direct {v0, p0}, Lkdy;-><init>(Lkea;)V

    .line 29
    .line 30
    .line 31
    iput-object v0, p0, Lkea;->c:Lqzl;

    .line 32
    .line 33
    invoke-virtual {p2, v0, p1}, Lqzm;->aa(Lqzl;Ljava/lang/String;)V

    .line 34
    .line 35
    .line 36
    new-instance p1, Lkdz;

    .line 37
    .line 38
    invoke-direct {p1, p0}, Lkdz;-><init>(Lkea;)V

    .line 39
    .line 40
    .line 41
    iput-object p1, p0, Lkea;->f:Lomj;

    .line 42
    .line 43
    const/4 p0, 0x3

    .line 44
    new-array p0, p0, [Lomh;

    .line 45
    .line 46
    sget-object p2, Lihw;->bS:Lomh;

    .line 47
    .line 48
    const/4 v0, 0x0

    .line 49
    aput-object p2, p0, v0

    .line 50
    .line 51
    sget-object p2, Lndf;->aB:Lomh;

    .line 52
    .line 53
    const/4 v0, 0x1

    .line 54
    aput-object p2, p0, v0

    .line 55
    .line 56
    sget-object p2, Lndf;->a:Lomh;

    .line 57
    .line 58
    const/4 v0, 0x2

    .line 59
    aput-object p2, p0, v0

    .line 60
    .line 61
    invoke-static {p1, p0}, Lomk;->k(Lomj;[Lomh;)V
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 62
    .line 63
    .line 64
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 65
    .line 66
    .line 67
    return-void

    .line 68
    :catchall_0
    move-exception p0

    .line 69
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 70
    .line 71
    .line 72
    throw p0
.end method

.method public final gc()V
    .locals 4

    .line 1
    const-string v0, "QualityBugReportAccessPointProviderModuleProvider$QualityBugReportAccessPointProviderModule.onDestroy"

    .line 2
    .line 3
    invoke-static {v0}, Landroid/os/Trace;->beginSection(Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    :try_start_0
    iget-object v0, p0, Lkea;->f:Lomj;

    .line 7
    .line 8
    const/4 v1, 0x0

    .line 9
    if-eqz v0, :cond_0

    .line 10
    .line 11
    invoke-static {v0}, Lomk;->l(Lomj;)V

    .line 12
    .line 13
    .line 14
    iput-object v1, p0, Lkea;->f:Lomj;

    .line 15
    .line 16
    :cond_0
    iget-object v0, p0, Lkea;->a:Lqzm;

    .line 17
    .line 18
    if-eqz v0, :cond_1

    .line 19
    .line 20
    iget-object v2, p0, Lkea;->c:Lqzl;

    .line 21
    .line 22
    if-eqz v2, :cond_1

    .line 23
    .line 24
    iget-object v3, p0, Lkea;->b:Ljava/lang/String;

    .line 25
    .line 26
    if-eqz v3, :cond_1

    .line 27
    .line 28
    invoke-virtual {v0, v2, v3}, Lqzm;->ai(Lqzl;Ljava/lang/String;)V

    .line 29
    .line 30
    .line 31
    :cond_1
    iput-object v1, p0, Lkea;->c:Lqzl;

    .line 32
    .line 33
    iput-object v1, p0, Lkea;->b:Ljava/lang/String;

    .line 34
    .line 35
    iput-object v1, p0, Lkea;->a:Lqzm;

    .line 36
    .line 37
    invoke-super {p0}, Lmvt;->gc()V
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 38
    .line 39
    .line 40
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 41
    .line 42
    .line 43
    return-void

    .line 44
    :catchall_0
    move-exception p0

    .line 45
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 46
    .line 47
    .line 48
    throw p0
.end method
