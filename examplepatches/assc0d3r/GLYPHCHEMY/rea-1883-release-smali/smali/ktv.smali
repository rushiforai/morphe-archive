.class public final Lktv;
.super Lmvt;
.source "PG"


# instance fields
.field private a:Lqzl;

.field private final b:Lqzm;


# direct methods
.method public constructor <init>(Landroid/content/Context;)V
    .locals 0

    .line 1
    invoke-direct {p0}, Lmvt;-><init>()V

    .line 2
    .line 3
    .line 4
    invoke-static {p1}, Lqzm;->I(Landroid/content/Context;)Lqzm;

    .line 5
    .line 6
    .line 7
    move-result-object p1

    .line 8
    iput-object p1, p0, Lktv;->b:Lqzm;

    .line 9
    .line 10
    return-void
.end method

.method private static e(Ljava/lang/String;)Lmuy;
    .locals 1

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
    const p0, 0x7f080503

    .line 9
    .line 10
    .line 11
    invoke-virtual {v0, p0}, Lmuy;->i(I)V

    .line 12
    .line 13
    .line 14
    const p0, 0x7f140b8b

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
    return-object v0
.end method


# virtual methods
.method protected final a(Landroid/content/Context;)Lmvh;
    .locals 6

    .line 1
    const p0, 0x7f1404b0

    .line 2
    .line 3
    .line 4
    invoke-virtual {p1, p0}, Landroid/content/Context;->getString(I)Ljava/lang/String;

    .line 5
    .line 6
    .line 7
    move-result-object p0

    .line 8
    invoke-static {p0}, Lktv;->e(Ljava/lang/String;)Lmuy;

    .line 9
    .line 10
    .line 11
    move-result-object p1

    .line 12
    const-string v0, "disabled"

    .line 13
    .line 14
    sget-object v1, Ljava/lang/Boolean;->TRUE:Ljava/lang/Boolean;

    .line 15
    .line 16
    invoke-virtual {p1, v0, v1}, Lmuy;->c(Ljava/lang/String;Ljava/lang/Object;)V

    .line 17
    .line 18
    .line 19
    const v0, 0x7f1402a8

    .line 20
    .line 21
    .line 22
    invoke-static {v0}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 23
    .line 24
    .line 25
    move-result-object v1

    .line 26
    const/16 v2, -0x275b

    .line 27
    .line 28
    invoke-virtual {p1, v2, v1}, Lmuy;->p(ILjava/lang/Object;)V

    .line 29
    .line 30
    .line 31
    invoke-virtual {p1, v0}, Lmuy;->g(I)V

    .line 32
    .line 33
    .line 34
    invoke-virtual {p1}, Lmuy;->a()Lmvd;

    .line 35
    .line 36
    .line 37
    move-result-object p1

    .line 38
    new-instance v0, Lmvh;

    .line 39
    .line 40
    new-instance v1, Llhc;

    .line 41
    .line 42
    const/4 v2, 0x0

    .line 43
    invoke-direct {v1, v2}, Llhc;-><init>([B)V

    .line 44
    .line 45
    .line 46
    invoke-static {p0}, Lktv;->e(Ljava/lang/String;)Lmuy;

    .line 47
    .line 48
    .line 49
    move-result-object v3

    .line 50
    const/16 v4, -0x27ce

    .line 51
    .line 52
    invoke-virtual {v3, v4, v2}, Lmuy;->p(ILjava/lang/Object;)V

    .line 53
    .line 54
    .line 55
    invoke-virtual {v3}, Lmuy;->a()Lmvd;

    .line 56
    .line 57
    .line 58
    move-result-object v3

    .line 59
    const/4 v5, 0x2

    .line 60
    invoke-virtual {v1, v5, v3}, Llhc;->i(ILmvd;)V

    .line 61
    .line 62
    .line 63
    invoke-static {p0}, Lktv;->e(Ljava/lang/String;)Lmuy;

    .line 64
    .line 65
    .line 66
    move-result-object v3

    .line 67
    const v5, 0x7f080501

    .line 68
    .line 69
    .line 70
    invoke-virtual {v3, v5}, Lmuy;->i(I)V

    .line 71
    .line 72
    .line 73
    invoke-virtual {v3, v4, v2}, Lmuy;->p(ILjava/lang/Object;)V

    .line 74
    .line 75
    .line 76
    invoke-virtual {v3}, Lmuy;->a()Lmvd;

    .line 77
    .line 78
    .line 79
    move-result-object v2

    .line 80
    const/4 v3, 0x3

    .line 81
    invoke-virtual {v1, v3, v2}, Llhc;->i(ILmvd;)V

    .line 82
    .line 83
    .line 84
    const/4 v2, 0x4

    .line 85
    invoke-virtual {v1, v2, p1}, Llhc;->i(ILmvd;)V

    .line 86
    .line 87
    .line 88
    invoke-static {p0}, Lktv;->e(Ljava/lang/String;)Lmuy;

    .line 89
    .line 90
    .line 91
    move-result-object p1

    .line 92
    const v2, 0x7f140b8b

    .line 93
    .line 94
    .line 95
    invoke-virtual {p1, v2}, Lmuy;->k(I)V

    .line 96
    .line 97
    .line 98
    invoke-virtual {p1}, Lmuy;->a()Lmvd;

    .line 99
    .line 100
    .line 101
    move-result-object p1

    .line 102
    const/4 v2, 0x6

    .line 103
    invoke-virtual {v1, v2, p1}, Llhc;->i(ILmvd;)V

    .line 104
    .line 105
    .line 106
    const/4 p1, 0x0

    .line 107
    invoke-direct {v0, p1, p0, v1}, Lmvh;-><init>(ILjava/lang/String;Llhc;)V

    .line 108
    .line 109
    .line 110
    return-object v0
.end method

.method protected final c()Z
    .locals 0

    .line 1
    const/4 p0, 0x1

    .line 2
    return p0
.end method

.method public final d()V
    .locals 3

    .line 1
    iget-object v0, p0, Lktv;->b:Lqzm;

    .line 2
    .line 3
    const v1, 0x7f140947

    .line 4
    .line 5
    .line 6
    const/4 v2, 0x0

    .line 7
    invoke-virtual {v0, v1, v2}, Lcgm;->x(IZ)Z

    .line 8
    .line 9
    .line 10
    move-result v0

    .line 11
    if-eqz v0, :cond_0

    .line 12
    .line 13
    invoke-virtual {p0}, Lmvt;->u()V

    .line 14
    .line 15
    .line 16
    goto :goto_0

    .line 17
    :cond_0
    invoke-virtual {p0}, Lmvt;->t()V

    .line 18
    .line 19
    .line 20
    :goto_0
    return-void
.end method

.method public final gb(Landroid/content/Context;Lqkv;)V
    .locals 1

    .line 1
    const-string v0, "DirectToDictationAccessPointProviderModule.onCreate"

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
    new-instance p1, Lktu;

    .line 10
    .line 11
    invoke-direct {p1, p0}, Lktu;-><init>(Lktv;)V

    .line 12
    .line 13
    .line 14
    iput-object p1, p0, Lktv;->a:Lqzl;

    .line 15
    .line 16
    iget-object p2, p0, Lktv;->b:Lqzm;

    .line 17
    .line 18
    const v0, 0x7f140947

    .line 19
    .line 20
    .line 21
    invoke-virtual {p2, p1, v0}, Lqzm;->Z(Lqzl;I)V

    .line 22
    .line 23
    .line 24
    invoke-virtual {p0}, Lktv;->d()V
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 25
    .line 26
    .line 27
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 28
    .line 29
    .line 30
    return-void

    .line 31
    :catchall_0
    move-exception p0

    .line 32
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 33
    .line 34
    .line 35
    throw p0
.end method

.method public final gc()V
    .locals 3

    .line 1
    const-string v0, "DirectToDictationAccessPointProviderModule.onDestroy"

    .line 2
    .line 3
    invoke-static {v0}, Landroid/os/Trace;->beginSection(Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    :try_start_0
    iget-object v0, p0, Lktv;->a:Lqzl;

    .line 7
    .line 8
    if-eqz v0, :cond_0

    .line 9
    .line 10
    iget-object v1, p0, Lktv;->b:Lqzm;

    .line 11
    .line 12
    const v2, 0x7f140947

    .line 13
    .line 14
    .line 15
    invoke-virtual {v1, v0, v2}, Lqzm;->ah(Lqzl;I)V

    .line 16
    .line 17
    .line 18
    const/4 v0, 0x0

    .line 19
    iput-object v0, p0, Lktv;->a:Lqzl;

    .line 20
    .line 21
    :cond_0
    invoke-super {p0}, Lmvt;->gc()V
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 22
    .line 23
    .line 24
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 25
    .line 26
    .line 27
    return-void

    .line 28
    :catchall_0
    move-exception p0

    .line 29
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 30
    .line 31
    .line 32
    throw p0
.end method

.method protected final hN(Landroid/content/Context;Landroid/view/inputmethod/EditorInfo;Landroid/view/inputmethod/EditorInfo;)Z
    .locals 0

    .line 1
    if-eqz p3, :cond_0

    .line 2
    .line 3
    move-object p2, p3

    .line 4
    :cond_0
    invoke-static {}, Lpmj;->f()Z

    .line 5
    .line 6
    .line 7
    move-result p0

    .line 8
    invoke-static {p1, p2, p0}, Lvki;->aF(Landroid/content/Context;Landroid/view/inputmethod/EditorInfo;Z)Z

    .line 9
    .line 10
    .line 11
    move-result p0

    .line 12
    return p0
.end method

.method protected final l(Landroid/content/Context;)Z
    .locals 0

    .line 1
    sget-object p0, Lsms;->y:Lomd;

    .line 2
    .line 3
    invoke-virtual {p0, p1}, Lomd;->d(Landroid/content/Context;)Lomh;

    .line 4
    .line 5
    .line 6
    move-result-object p0

    .line 7
    invoke-static {p0}, Lktv;->w(Lomh;)Z

    .line 8
    .line 9
    .line 10
    move-result p0

    .line 11
    return p0
.end method
