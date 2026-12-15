.class final Lhta;
.super Lacws;
.source "PG"

# interfaces
.implements Lacxw;


# instance fields
.field a:I

.field final synthetic b:Lhtb;

.field final synthetic c:Landroid/content/Context;

.field final synthetic d:I

.field final synthetic e:Lovd;

.field final synthetic f:Lhzh;


# direct methods
.method public constructor <init>(Lhtb;Lhzh;Landroid/content/Context;ILovd;Lacvx;)V
    .locals 0

    .line 1
    iput-object p1, p0, Lhta;->b:Lhtb;

    .line 2
    .line 3
    iput-object p2, p0, Lhta;->f:Lhzh;

    .line 4
    .line 5
    iput-object p3, p0, Lhta;->c:Landroid/content/Context;

    .line 6
    .line 7
    iput p4, p0, Lhta;->d:I

    .line 8
    .line 9
    iput-object p5, p0, Lhta;->e:Lovd;

    .line 10
    .line 11
    const/4 p1, 0x2

    .line 12
    invoke-direct {p0, p1, p6}, Lacws;-><init>(ILacvx;)V

    .line 13
    .line 14
    .line 15
    return-void
.end method


# virtual methods
.method public final bridge synthetic a(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    .locals 0

    .line 1
    check-cast p1, Ladci;

    .line 2
    .line 3
    check-cast p2, Lacvx;

    .line 4
    .line 5
    invoke-virtual {p0, p1, p2}, Lacwm;->c(Ljava/lang/Object;Lacvx;)Lacvx;

    .line 6
    .line 7
    .line 8
    move-result-object p0

    .line 9
    sget-object p1, Lactx;->a:Lactx;

    .line 10
    .line 11
    check-cast p0, Lhta;

    .line 12
    .line 13
    invoke-virtual {p0, p1}, Lhta;->b(Ljava/lang/Object;)Ljava/lang/Object;

    .line 14
    .line 15
    .line 16
    move-result-object p0

    .line 17
    return-object p0
.end method

.method public final b(Ljava/lang/Object;)Ljava/lang/Object;
    .locals 9

    .line 1
    sget-object v0, Lacwf;->a:Lacwf;

    .line 2
    .line 3
    iget v1, p0, Lhta;->a:I

    .line 4
    .line 5
    invoke-static {p1}, Lacsp;->P(Ljava/lang/Object;)V

    .line 6
    .line 7
    .line 8
    if-nez v1, :cond_1

    .line 9
    .line 10
    iget-object p1, p0, Lhta;->b:Lhtb;

    .line 11
    .line 12
    iget-object v1, p0, Lhta;->f:Lhzh;

    .line 13
    .line 14
    iget-object v2, p0, Lhta;->c:Landroid/content/Context;

    .line 15
    .line 16
    iget v3, p0, Lhta;->d:I

    .line 17
    .line 18
    iget-object v4, p0, Lhta;->e:Lovd;

    .line 19
    .line 20
    const/4 v5, 0x1

    .line 21
    iput v5, p0, Lhta;->a:I

    .line 22
    .line 23
    invoke-interface {p0}, Lacvx;->dm()Lacwc;

    .line 24
    .line 25
    .line 26
    move-result-object v6

    .line 27
    invoke-static {v6}, Lacyz;->D(Lacwc;)V

    .line 28
    .line 29
    .line 30
    sget-object v6, Louz;->l:Louz;

    .line 31
    .line 32
    iget-boolean v7, v4, Lovd;->d:Z

    .line 33
    .line 34
    invoke-virtual {p1, v1, v7}, Lhtb;->h(Lhzh;Z)Ljava/lang/String;

    .line 35
    .line 36
    .line 37
    move-result-object v7

    .line 38
    const/16 v8, 0x8

    .line 39
    .line 40
    new-array v8, v8, [Ljava/lang/Object;

    .line 41
    .line 42
    aput-object v7, v8, v5

    .line 43
    .line 44
    invoke-virtual {p1, v1}, Lhtb;->c(Lhzh;)Lrmc;

    .line 45
    .line 46
    .line 47
    move-result-object v5

    .line 48
    const/4 v7, 0x2

    .line 49
    aput-object v5, v8, v7

    .line 50
    .line 51
    invoke-static {v2}, Lrme;->e(Landroid/content/Context;)Z

    .line 52
    .line 53
    .line 54
    move-result v2

    .line 55
    invoke-static {v2}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;

    .line 56
    .line 57
    .line 58
    move-result-object v2

    .line 59
    const/4 v5, 0x3

    .line 60
    aput-object v2, v8, v5

    .line 61
    .line 62
    invoke-virtual {p1, v1}, Lhtb;->j(Lhzh;)Z

    .line 63
    .line 64
    .line 65
    move-result v2

    .line 66
    invoke-static {v2}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;

    .line 67
    .line 68
    .line 69
    move-result-object v2

    .line 70
    const/4 v5, 0x4

    .line 71
    aput-object v2, v8, v5

    .line 72
    .line 73
    iget-object v2, p1, Lhtb;->c:Lrco;

    .line 74
    .line 75
    iget-object v2, v2, Lrco;->i:Lj$/util/Optional;

    .line 76
    .line 77
    const-string v5, "conversationHistory(...)"

    .line 78
    .line 79
    invoke-static {v2, v5}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 80
    .line 81
    .line 82
    const-string v5, ""

    .line 83
    .line 84
    invoke-static {v2, v5}, Lacyo;->D(Lj$/util/Optional;Ljava/lang/Object;)Ljava/lang/Object;

    .line 85
    .line 86
    .line 87
    move-result-object v2

    .line 88
    const/4 v5, 0x5

    .line 89
    aput-object v2, v8, v5

    .line 90
    .line 91
    new-instance v2, Ljava/lang/Integer;

    .line 92
    .line 93
    invoke-direct {v2, v3}, Ljava/lang/Integer;-><init>(I)V

    .line 94
    .line 95
    .line 96
    const/4 v5, 0x6

    .line 97
    aput-object v2, v8, v5

    .line 98
    .line 99
    iget-object v2, p1, Lhtb;->d:Lwyx;

    .line 100
    .line 101
    invoke-virtual {v2}, Lwyx;->size()I

    .line 102
    .line 103
    .line 104
    move-result v2

    .line 105
    new-instance v5, Ljava/lang/Integer;

    .line 106
    .line 107
    invoke-direct {v5, v2}, Ljava/lang/Integer;-><init>(I)V

    .line 108
    .line 109
    .line 110
    const/4 v2, 0x0

    .line 111
    aput-object v4, v8, v2

    .line 112
    .line 113
    const/4 v2, 0x7

    .line 114
    aput-object v5, v8, v2

    .line 115
    .line 116
    iget-object v2, p1, Lhtb;->a:Lqhw;

    .line 117
    .line 118
    invoke-interface {v2, v6, v8}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 119
    .line 120
    .line 121
    invoke-virtual {p1, v1, v3, v4, p0}, Lhtb;->d(Lhzh;ILovd;Lacvx;)Ljava/lang/Object;

    .line 122
    .line 123
    .line 124
    move-result-object p0

    .line 125
    if-eq p0, v0, :cond_0

    .line 126
    .line 127
    sget-object p0, Lactx;->a:Lactx;

    .line 128
    .line 129
    :cond_0
    if-eq p0, v0, :cond_2

    .line 130
    .line 131
    :cond_1
    sget-object v0, Lactx;->a:Lactx;

    .line 132
    .line 133
    :cond_2
    return-object v0
.end method

.method public final c(Ljava/lang/Object;Lacvx;)Lacvx;
    .locals 7

    .line 1
    new-instance v0, Lhta;

    .line 2
    .line 3
    iget-object v1, p0, Lhta;->b:Lhtb;

    .line 4
    .line 5
    iget-object v2, p0, Lhta;->f:Lhzh;

    .line 6
    .line 7
    iget-object v3, p0, Lhta;->c:Landroid/content/Context;

    .line 8
    .line 9
    iget v4, p0, Lhta;->d:I

    .line 10
    .line 11
    iget-object v5, p0, Lhta;->e:Lovd;

    .line 12
    .line 13
    move-object v6, p2

    .line 14
    invoke-direct/range {v0 .. v6}, Lhta;-><init>(Lhtb;Lhzh;Landroid/content/Context;ILovd;Lacvx;)V

    .line 15
    .line 16
    .line 17
    return-object v0
.end method
