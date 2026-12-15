.class abstract Lpyt;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lqkl;


# direct methods
.method public constructor <init>()V
    .locals 0

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    return-void
.end method


# virtual methods
.method protected abstract b()I
.end method

.method protected abstract c()Ljava/lang/Class;
.end method

.method protected abstract d()[Ljava/lang/String;
.end method

.method protected abstract e()[Ljava/lang/String;
.end method

.method protected abstract f()I
.end method

.method public final getModuleDef(Landroid/content/Context;)Lqkv;
    .locals 10

    .line 1
    invoke-virtual {p0}, Lpyt;->c()Ljava/lang/Class;

    .line 2
    .line 3
    .line 4
    move-result-object v0

    .line 5
    invoke-virtual {p0}, Lpyt;->c()Ljava/lang/Class;

    .line 6
    .line 7
    .line 8
    move-result-object v1

    .line 9
    sget-object v2, Lqku;->b:Lqku;

    .line 10
    .line 11
    new-instance v3, Lqkt;

    .line 12
    .line 13
    invoke-virtual {p0}, Lpyt;->f()I

    .line 14
    .line 15
    .line 16
    move-result v4

    .line 17
    invoke-direct {v3, v4, v0, v1, v2}, Lqkt;-><init>(ILjava/lang/Class;Ljava/lang/Class;Lqku;)V

    .line 18
    .line 19
    .line 20
    sget-object v0, Lqkq;->a:Lxhg;

    .line 21
    .line 22
    new-instance v0, Lqkn;

    .line 23
    .line 24
    invoke-direct {v0}, Lqkn;-><init>()V

    .line 25
    .line 26
    .line 27
    const/4 v1, 0x1

    .line 28
    new-array v1, v1, [Lqpc;

    .line 29
    .line 30
    const/4 v2, 0x0

    .line 31
    sget-object v4, Lpmd;->a:Lqpc;

    .line 32
    .line 33
    aput-object v4, v1, v2

    .line 34
    .line 35
    invoke-virtual {v0, v1}, Lqkn;->h([Lqpc;)V

    .line 36
    .line 37
    .line 38
    invoke-virtual {p0}, Lpyt;->b()I

    .line 39
    .line 40
    .line 41
    move-result v1

    .line 42
    invoke-virtual {p1, v1}, Landroid/content/Context;->getString(I)Ljava/lang/String;

    .line 43
    .line 44
    .line 45
    move-result-object p1

    .line 46
    invoke-virtual {v0, p1}, Lqkn;->f(Ljava/lang/String;)V

    .line 47
    .line 48
    .line 49
    new-instance v4, Lqkp;

    .line 50
    .line 51
    invoke-virtual {p0}, Lpyt;->d()[Ljava/lang/String;

    .line 52
    .line 53
    .line 54
    move-result-object v6

    .line 55
    const/4 v8, 0x0

    .line 56
    const/4 v9, 0x1

    .line 57
    const/4 v5, 0x0

    .line 58
    const/4 v7, 0x0

    .line 59
    invoke-direct/range {v4 .. v9}, Lqkp;-><init>(Lomh;[Ljava/lang/String;Ljava/lang/String;ZZ)V

    .line 60
    .line 61
    .line 62
    invoke-virtual {v0, v4}, Lqkn;->b(Lqkp;)V

    .line 63
    .line 64
    .line 65
    new-instance v4, Lqkp;

    .line 66
    .line 67
    invoke-virtual {p0}, Lpyt;->e()[Ljava/lang/String;

    .line 68
    .line 69
    .line 70
    move-result-object v6

    .line 71
    invoke-direct/range {v4 .. v9}, Lqkp;-><init>(Lomh;[Ljava/lang/String;Ljava/lang/String;ZZ)V

    .line 72
    .line 73
    .line 74
    invoke-virtual {v0, v4}, Lqkn;->b(Lqkp;)V

    .line 75
    .line 76
    .line 77
    new-instance v4, Lqkp;

    .line 78
    .line 79
    invoke-virtual {p0}, Lpyt;->d()[Ljava/lang/String;

    .line 80
    .line 81
    .line 82
    move-result-object p1

    .line 83
    invoke-virtual {p0}, Lpyt;->e()[Ljava/lang/String;

    .line 84
    .line 85
    .line 86
    move-result-object p0

    .line 87
    const-class v1, Ljava/lang/String;

    .line 88
    .line 89
    invoke-static {p1, p0, v1}, Lxku;->v([Ljava/lang/Object;[Ljava/lang/Object;Ljava/lang/Class;)[Ljava/lang/Object;

    .line 90
    .line 91
    .line 92
    move-result-object p0

    .line 93
    move-object v6, p0

    .line 94
    check-cast v6, [Ljava/lang/String;

    .line 95
    .line 96
    invoke-direct/range {v4 .. v9}, Lqkp;-><init>(Lomh;[Ljava/lang/String;Ljava/lang/String;ZZ)V

    .line 97
    .line 98
    .line 99
    invoke-virtual {v0, v4}, Lqkn;->d(Lqkp;)V

    .line 100
    .line 101
    .line 102
    new-instance v4, Lqkp;

    .line 103
    .line 104
    const/4 v8, 0x1

    .line 105
    const/4 v9, 0x0

    .line 106
    const/4 v6, 0x0

    .line 107
    const-string v7, "handwriting"

    .line 108
    .line 109
    invoke-direct/range {v4 .. v9}, Lqkp;-><init>(Lomh;[Ljava/lang/String;Ljava/lang/String;ZZ)V

    .line 110
    .line 111
    .line 112
    invoke-virtual {v0, v4}, Lqkn;->d(Lqkp;)V

    .line 113
    .line 114
    .line 115
    iput-object v0, v3, Lqkt;->f:Lqkn;

    .line 116
    .line 117
    new-instance p0, Lqkv;

    .line 118
    .line 119
    invoke-direct {p0, v3}, Lqkv;-><init>(Lqkt;)V

    .line 120
    .line 121
    .line 122
    return-object p0
.end method
