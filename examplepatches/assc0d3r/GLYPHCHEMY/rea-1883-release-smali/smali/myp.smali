.class final Lmyp;
.super Ljava/lang/Object;
.source "PG"


# instance fields
.field public final a:Lmvh;

.field public final b:Lmvh;

.field public c:Lmvh;

.field public final d:Lpmi;

.field public e:Z

.field public f:Landroid/view/View;

.field public g:I


# direct methods
.method public constructor <init>(Landroid/content/Context;)V
    .locals 9

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    const/4 v0, 0x1

    .line 5
    iput v0, p0, Lmyp;->g:I

    .line 6
    .line 7
    const v1, 0x7f1404c3

    .line 8
    .line 9
    .line 10
    invoke-virtual {p1, v1}, Landroid/content/Context;->getString(I)Ljava/lang/String;

    .line 11
    .line 12
    .line 13
    move-result-object p1

    .line 14
    new-instance v1, Lmvh;

    .line 15
    .line 16
    new-instance v2, Llhc;

    .line 17
    .line 18
    const/4 v3, 0x0

    .line 19
    invoke-direct {v2, v3}, Llhc;-><init>([B)V

    .line 20
    .line 21
    .line 22
    const/4 v4, 0x0

    .line 23
    invoke-direct {p0, p1, v4}, Lmyp;->c(Ljava/lang/String;Z)Lmuy;

    .line 24
    .line 25
    .line 26
    move-result-object v5

    .line 27
    const v6, 0x7f080567

    .line 28
    .line 29
    .line 30
    invoke-virtual {v5, v6}, Lmuy;->i(I)V

    .line 31
    .line 32
    .line 33
    invoke-virtual {v5}, Lmuy;->a()Lmvd;

    .line 34
    .line 35
    .line 36
    move-result-object v5

    .line 37
    const/4 v6, 0x2

    .line 38
    invoke-virtual {v2, v6, v5}, Llhc;->i(ILmvd;)V

    .line 39
    .line 40
    .line 41
    invoke-direct {p0, p1, v0}, Lmyp;->c(Ljava/lang/String;Z)Lmuy;

    .line 42
    .line 43
    .line 44
    move-result-object v5

    .line 45
    const v7, 0x7f08042d

    .line 46
    .line 47
    .line 48
    invoke-virtual {v5, v7}, Lmuy;->i(I)V

    .line 49
    .line 50
    .line 51
    invoke-virtual {v5}, Lmuy;->a()Lmvd;

    .line 52
    .line 53
    .line 54
    move-result-object v5

    .line 55
    const/4 v7, 0x3

    .line 56
    invoke-virtual {v2, v7, v5}, Llhc;->i(ILmvd;)V

    .line 57
    .line 58
    .line 59
    const v5, 0x7f0b04f8

    .line 60
    .line 61
    .line 62
    invoke-direct {v1, v5, p1, v2}, Lmvh;-><init>(ILjava/lang/String;Llhc;)V

    .line 63
    .line 64
    .line 65
    iput-object v1, p0, Lmyp;->a:Lmvh;

    .line 66
    .line 67
    new-instance v2, Lmvh;

    .line 68
    .line 69
    new-instance v8, Llhc;

    .line 70
    .line 71
    invoke-direct {v8, v3}, Llhc;-><init>([B)V

    .line 72
    .line 73
    .line 74
    invoke-static {p1, v4}, Lmyp;->d(Ljava/lang/String;Z)Lmuy;

    .line 75
    .line 76
    .line 77
    move-result-object v3

    .line 78
    const v4, 0x7f0806c7

    .line 79
    .line 80
    .line 81
    invoke-virtual {v3, v4}, Lmuy;->i(I)V

    .line 82
    .line 83
    .line 84
    invoke-virtual {v3}, Lmuy;->a()Lmvd;

    .line 85
    .line 86
    .line 87
    move-result-object v3

    .line 88
    invoke-virtual {v8, v6, v3}, Llhc;->i(ILmvd;)V

    .line 89
    .line 90
    .line 91
    invoke-static {p1, v0}, Lmyp;->d(Ljava/lang/String;Z)Lmuy;

    .line 92
    .line 93
    .line 94
    move-result-object v0

    .line 95
    invoke-virtual {v0, v4}, Lmuy;->i(I)V

    .line 96
    .line 97
    .line 98
    invoke-virtual {v0}, Lmuy;->a()Lmvd;

    .line 99
    .line 100
    .line 101
    move-result-object v0

    .line 102
    invoke-virtual {v8, v7, v0}, Llhc;->i(ILmvd;)V

    .line 103
    .line 104
    .line 105
    invoke-direct {v2, v5, p1, v8}, Lmvh;-><init>(ILjava/lang/String;Llhc;)V

    .line 106
    .line 107
    .line 108
    iput-object v2, p0, Lmyp;->b:Lmvh;

    .line 109
    .line 110
    iput-object v1, p0, Lmyp;->c:Lmvh;

    .line 111
    .line 112
    new-instance p1, Lmyo;

    .line 113
    .line 114
    invoke-direct {p1, p0}, Lmyo;-><init>(Lmyp;)V

    .line 115
    .line 116
    .line 117
    iput-object p1, p0, Lmyp;->d:Lpmi;

    .line 118
    .line 119
    sget-object p0, Lnqi;->a:Lnqi;

    .line 120
    .line 121
    invoke-virtual {p1, p0}, Lpmi;->f(Ljava/util/concurrent/Executor;)V

    .line 122
    .line 123
    .line 124
    return-void
.end method

.method private final c(Ljava/lang/String;Z)Lmuy;
    .locals 2

    .line 1
    invoke-static {p1, p2}, Lmyp;->d(Ljava/lang/String;Z)Lmuy;

    .line 2
    .line 3
    .line 4
    move-result-object p1

    .line 5
    new-instance v0, Lmym;

    .line 6
    .line 7
    const/4 v1, 0x0

    .line 8
    invoke-direct {v0, p0, p2, v1}, Lmym;-><init>(Ljava/lang/Object;ZI)V

    .line 9
    .line 10
    .line 11
    iput-object v0, p1, Lmuy;->g:Lmvb;

    .line 12
    .line 13
    new-instance p2, Lmyn;

    .line 14
    .line 15
    invoke-direct {p2, p0}, Lmyn;-><init>(Lmyp;)V

    .line 16
    .line 17
    .line 18
    iput-object p2, p1, Lmuy;->h:Lmva;

    .line 19
    .line 20
    return-object p1
.end method

.method private static d(Ljava/lang/String;Z)Lmuy;
    .locals 4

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
    if-eqz p1, :cond_0

    .line 9
    .line 10
    const p0, 0x7f1401a7

    .line 11
    .line 12
    .line 13
    goto :goto_0

    .line 14
    :cond_0
    const p0, 0x7f140855

    .line 15
    .line 16
    .line 17
    :goto_0
    invoke-virtual {v0, p0}, Lmuy;->h(I)V

    .line 18
    .line 19
    .line 20
    const p0, 0x7fffffff

    .line 21
    .line 22
    .line 23
    const/4 v1, 0x0

    .line 24
    if-eqz p1, :cond_1

    .line 25
    .line 26
    new-instance v2, Lqey;

    .line 27
    .line 28
    const v3, -0x9c46

    .line 29
    .line 30
    .line 31
    invoke-direct {v2, v3, v1, v1, p0}, Lqey;-><init>(ILqex;Ljava/lang/Object;I)V

    .line 32
    .line 33
    .line 34
    goto :goto_1

    .line 35
    :cond_1
    new-instance v2, Lqey;

    .line 36
    .line 37
    const v3, -0x9c45

    .line 38
    .line 39
    .line 40
    invoke-direct {v2, v3, v1, v1, p0}, Lqey;-><init>(ILqex;Ljava/lang/Object;I)V

    .line 41
    .line 42
    .line 43
    :goto_1
    invoke-virtual {v0, v2}, Lmuy;->o(Lqey;)V

    .line 44
    .line 45
    .line 46
    const-string p0, "default"

    .line 47
    .line 48
    sget-object v1, Ljava/lang/Boolean;->TRUE:Ljava/lang/Boolean;

    .line 49
    .line 50
    invoke-virtual {v0, p0, v1}, Lmuy;->c(Ljava/lang/String;Ljava/lang/Object;)V

    .line 51
    .line 52
    .line 53
    const p0, 0x7f0e06ea

    .line 54
    .line 55
    .line 56
    invoke-static {p0}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 57
    .line 58
    .line 59
    move-result-object p0

    .line 60
    const-string v1, "layout"

    .line 61
    .line 62
    invoke-virtual {v0, v1, p0}, Lmuy;->c(Ljava/lang/String;Ljava/lang/Object;)V

    .line 63
    .line 64
    .line 65
    invoke-static {p1}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;

    .line 66
    .line 67
    .line 68
    move-result-object p0

    .line 69
    const-string p1, "closeAction"

    .line 70
    .line 71
    invoke-virtual {v0, p1, p0}, Lmuy;->c(Ljava/lang/String;Ljava/lang/Object;)V

    .line 72
    .line 73
    .line 74
    return-object v0
.end method


# virtual methods
.method public final a()V
    .locals 1

    .line 1
    iget-object p0, p0, Lmyp;->f:Landroid/view/View;

    .line 2
    .line 3
    instance-of v0, p0, Lcom/google/android/libraries/inputmethod/accesspoint/impl/AnimatedAccessPointEntryIconView;

    .line 4
    .line 5
    if-eqz v0, :cond_0

    .line 6
    .line 7
    check-cast p0, Lcom/google/android/libraries/inputmethod/accesspoint/impl/AnimatedAccessPointEntryIconView;

    .line 8
    .line 9
    invoke-virtual {p0}, Lcom/google/android/libraries/inputmethod/accesspoint/impl/AnimatedAccessPointEntryIconView;->start()V

    .line 10
    .line 11
    .line 12
    :cond_0
    return-void
.end method

.method public final b(ZZ)V
    .locals 0

    .line 1
    if-eqz p1, :cond_1

    .line 2
    .line 3
    if-eqz p2, :cond_0

    .line 4
    .line 5
    const/4 p1, 0x3

    .line 6
    goto :goto_0

    .line 7
    :cond_0
    const/4 p1, 0x2

    .line 8
    goto :goto_0

    .line 9
    :cond_1
    const/4 p1, 0x4

    .line 10
    :goto_0
    iput p1, p0, Lmyp;->g:I

    .line 11
    .line 12
    iget-object p0, p0, Lmyp;->c:Lmvh;

    .line 13
    .line 14
    invoke-virtual {p0, p1}, Lmvh;->b(I)V

    .line 15
    .line 16
    .line 17
    return-void
.end method
