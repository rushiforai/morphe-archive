.class public final Lrqt;
.super Lmvt;
.source "PG"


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
    const p0, 0x7f0804b3

    .line 9
    .line 10
    .line 11
    invoke-virtual {v0, p0}, Lmuy;->i(I)V

    .line 12
    .line 13
    .line 14
    const p0, 0x7f14069f

    .line 15
    .line 16
    .line 17
    invoke-virtual {v0, p0}, Lmuy;->j(I)V

    .line 18
    .line 19
    .line 20
    const p0, 0x7f1411da

    .line 21
    .line 22
    .line 23
    invoke-virtual {v0, p0}, Lmuy;->h(I)V

    .line 24
    .line 25
    .line 26
    invoke-virtual {v0}, Lmuy;->n()V

    .line 27
    .line 28
    .line 29
    return-object v0
.end method


# virtual methods
.method protected final a(Landroid/content/Context;)Lmvh;
    .locals 6

    .line 1
    const p0, 0x7f1404be

    .line 2
    .line 3
    .line 4
    invoke-virtual {p1, p0}, Landroid/content/Context;->getString(I)Ljava/lang/String;

    .line 5
    .line 6
    .line 7
    move-result-object p0

    .line 8
    invoke-static {p0}, Lrqt;->d(Ljava/lang/String;)Lmuy;

    .line 9
    .line 10
    .line 11
    move-result-object p1

    .line 12
    const-string v0, "not_close_more_access_points"

    .line 13
    .line 14
    sget-object v1, Ljava/lang/Boolean;->TRUE:Ljava/lang/Boolean;

    .line 15
    .line 16
    invoke-virtual {p1, v0, v1}, Lmuy;->c(Ljava/lang/String;Ljava/lang/Object;)V

    .line 17
    .line 18
    .line 19
    new-instance v0, Leux;

    .line 20
    .line 21
    const/16 v1, 0xa

    .line 22
    .line 23
    invoke-direct {v0, v1}, Leux;-><init>(I)V

    .line 24
    .line 25
    .line 26
    invoke-virtual {p1, v0}, Lmuy;->q(Ljava/lang/Runnable;)V

    .line 27
    .line 28
    .line 29
    invoke-virtual {p1}, Lmuy;->a()Lmvd;

    .line 30
    .line 31
    .line 32
    move-result-object p1

    .line 33
    invoke-static {p0}, Lrqt;->d(Ljava/lang/String;)Lmuy;

    .line 34
    .line 35
    .line 36
    move-result-object v0

    .line 37
    const-string v1, "disabled"

    .line 38
    .line 39
    sget-object v2, Ljava/lang/Boolean;->TRUE:Ljava/lang/Boolean;

    .line 40
    .line 41
    invoke-virtual {v0, v1, v2}, Lmuy;->c(Ljava/lang/String;Ljava/lang/Object;)V

    .line 42
    .line 43
    .line 44
    const v1, 0x7f1411db

    .line 45
    .line 46
    .line 47
    invoke-static {v1}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 48
    .line 49
    .line 50
    move-result-object v2

    .line 51
    const/16 v3, -0x275b

    .line 52
    .line 53
    invoke-virtual {v0, v3, v2}, Lmuy;->p(ILjava/lang/Object;)V

    .line 54
    .line 55
    .line 56
    invoke-virtual {v0, v1}, Lmuy;->g(I)V

    .line 57
    .line 58
    .line 59
    invoke-virtual {v0}, Lmuy;->a()Lmvd;

    .line 60
    .line 61
    .line 62
    move-result-object v0

    .line 63
    invoke-static {p0}, Lrqt;->d(Ljava/lang/String;)Lmuy;

    .line 64
    .line 65
    .line 66
    move-result-object v1

    .line 67
    const v2, 0x7f14069f

    .line 68
    .line 69
    .line 70
    invoke-virtual {v1, v2}, Lmuy;->k(I)V

    .line 71
    .line 72
    .line 73
    invoke-virtual {v1}, Lmuy;->a()Lmvd;

    .line 74
    .line 75
    .line 76
    move-result-object v1

    .line 77
    new-instance v2, Lmvh;

    .line 78
    .line 79
    const/4 v3, 0x0

    .line 80
    filled-new-array {v3}, [I

    .line 81
    .line 82
    .line 83
    move-result-object v3

    .line 84
    new-instance v4, Llhc;

    .line 85
    .line 86
    const/4 v5, 0x0

    .line 87
    invoke-direct {v4, v5}, Llhc;-><init>([B)V

    .line 88
    .line 89
    .line 90
    const/4 v5, 0x2

    .line 91
    invoke-virtual {v4, v5, p1}, Llhc;->i(ILmvd;)V

    .line 92
    .line 93
    .line 94
    const/4 p1, 0x4

    .line 95
    invoke-virtual {v4, p1, v0}, Llhc;->i(ILmvd;)V

    .line 96
    .line 97
    .line 98
    const/4 p1, 0x6

    .line 99
    invoke-virtual {v4, p1, v1}, Llhc;->i(ILmvd;)V

    .line 100
    .line 101
    .line 102
    invoke-direct {v2, v3, p0, v4}, Lmvh;-><init>([ILjava/lang/String;Llhc;)V

    .line 103
    .line 104
    .line 105
    return-object v2
.end method

.method protected final c()Z
    .locals 0

    .line 1
    const/4 p0, 0x1

    .line 2
    return p0
.end method

.method protected final l(Landroid/content/Context;)Z
    .locals 1

    .line 1
    sget-object p0, Lrra;->a:Lomh;

    .line 2
    .line 3
    invoke-static {p1}, Lqzm;->I(Landroid/content/Context;)Lqzm;

    .line 4
    .line 5
    .line 6
    move-result-object p0

    .line 7
    const v0, 0x7f140915

    .line 8
    .line 9
    .line 10
    invoke-virtual {p1, v0}, Landroid/content/Context;->getString(I)Ljava/lang/String;

    .line 11
    .line 12
    .line 13
    move-result-object p1

    .line 14
    invoke-virtual {p0, p1}, Lqzm;->ao(Ljava/lang/String;)Z

    .line 15
    .line 16
    .line 17
    move-result p0

    .line 18
    if-nez p0, :cond_0

    .line 19
    .line 20
    sget-object p0, Lrra;->a:Lomh;

    .line 21
    .line 22
    invoke-static {p0}, Lrqt;->w(Lomh;)Z

    .line 23
    .line 24
    .line 25
    move-result p0

    .line 26
    if-nez p0, :cond_0

    .line 27
    .line 28
    const/4 p0, 0x0

    .line 29
    goto :goto_0

    .line 30
    :cond_0
    const/4 p0, 0x1

    .line 31
    :goto_0
    return p0
.end method
