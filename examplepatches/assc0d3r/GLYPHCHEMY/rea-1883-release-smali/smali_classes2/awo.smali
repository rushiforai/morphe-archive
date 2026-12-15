.class public final Lawo;
.super Lard;
.source "PG"


# instance fields
.field final a:Lycb;

.field public o:Lbdi;

.field public p:Lard;

.field public q:Lawq;


# direct methods
.method public constructor <init>(Landroid/util/Size;I)V
    .locals 0

    .line 1
    invoke-direct {p0, p1, p2}, Lard;-><init>(Landroid/util/Size;I)V

    .line 2
    .line 3
    .line 4
    new-instance p1, Lakz;

    .line 5
    .line 6
    const/16 p2, 0xa

    .line 7
    .line 8
    invoke-direct {p1, p0, p2}, Lakz;-><init>(Ljava/lang/Object;I)V

    .line 9
    .line 10
    .line 11
    invoke-static {p1}, Lbou;->C(Lbdk;)Lycb;

    .line 12
    .line 13
    .line 14
    move-result-object p1

    .line 15
    iput-object p1, p0, Lawo;->a:Lycb;

    .line 16
    .line 17
    return-void
.end method


# virtual methods
.method protected final a()Lycb;
    .locals 0

    .line 1
    iget-object p0, p0, Lawo;->a:Lycb;

    .line 2
    .line 3
    return-object p0
.end method

.method public final d()V
    .locals 2

    .line 1
    invoke-super {p0}, Lard;->d()V

    .line 2
    .line 3
    .line 4
    new-instance v0, Lawn;

    .line 5
    .line 6
    const/4 v1, 0x2

    .line 7
    invoke-direct {v0, p0, v1}, Lawn;-><init>(Ljava/lang/Object;I)V

    .line 8
    .line 9
    .line 10
    invoke-static {v0}, Laus;->i(Ljava/lang/Runnable;)V

    .line 11
    .line 12
    .line 13
    return-void
.end method

.method public final i(Lard;Ljava/lang/Runnable;)Z
    .locals 7

    .line 1
    invoke-static {}, Laus;->h()V

    .line 2
    .line 3
    .line 4
    invoke-static {p1}, Lbou;->m(Ljava/lang/Object;)V

    .line 5
    .line 6
    .line 7
    iget-object v0, p0, Lawo;->p:Lard;

    .line 8
    .line 9
    const/4 v1, 0x0

    .line 10
    if-eq v0, p1, :cond_2

    .line 11
    .line 12
    const/4 v2, 0x1

    .line 13
    if-nez v0, :cond_0

    .line 14
    .line 15
    move v0, v2

    .line 16
    goto :goto_0

    .line 17
    :cond_0
    move v0, v1

    .line 18
    :goto_0
    const-string v3, "A different provider has been set. To change the provider, call SurfaceEdge#invalidate before calling SurfaceEdge#setProvider"

    .line 19
    .line 20
    invoke-static {v0, v3}, Lbou;->i(ZLjava/lang/String;)V

    .line 21
    .line 22
    .line 23
    iget-object v0, p0, Lard;->l:Landroid/util/Size;

    .line 24
    .line 25
    iget-object v3, p1, Lard;->l:Landroid/util/Size;

    .line 26
    .line 27
    invoke-virtual {v0, v3}, Landroid/util/Size;->equals(Ljava/lang/Object;)Z

    .line 28
    .line 29
    .line 30
    move-result v4

    .line 31
    const/4 v5, 0x2

    .line 32
    new-array v6, v5, [Ljava/lang/Object;

    .line 33
    .line 34
    aput-object v0, v6, v1

    .line 35
    .line 36
    aput-object v3, v6, v2

    .line 37
    .line 38
    const-string v0, "The provider\'s size(%s) must match the parent(%s)"

    .line 39
    .line 40
    invoke-static {v0, v6}, Ljava/lang/String;->format(Ljava/lang/String;[Ljava/lang/Object;)Ljava/lang/String;

    .line 41
    .line 42
    .line 43
    move-result-object v0

    .line 44
    invoke-static {v4, v0}, Lbou;->h(ZLjava/lang/Object;)V

    .line 45
    .line 46
    .line 47
    iget v0, p0, Lard;->m:I

    .line 48
    .line 49
    iget v3, p1, Lard;->m:I

    .line 50
    .line 51
    if-ne v0, v3, :cond_1

    .line 52
    .line 53
    move v4, v2

    .line 54
    goto :goto_1

    .line 55
    :cond_1
    move v4, v1

    .line 56
    :goto_1
    invoke-static {v0}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 57
    .line 58
    .line 59
    move-result-object v0

    .line 60
    new-array v5, v5, [Ljava/lang/Object;

    .line 61
    .line 62
    aput-object v0, v5, v1

    .line 63
    .line 64
    invoke-static {v3}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 65
    .line 66
    .line 67
    move-result-object v0

    .line 68
    aput-object v0, v5, v2

    .line 69
    .line 70
    const-string v0, "The provider\'s format(%s) must match the parent(%s)"

    .line 71
    .line 72
    invoke-static {v0, v5}, Ljava/lang/String;->format(Ljava/lang/String;[Ljava/lang/Object;)Ljava/lang/String;

    .line 73
    .line 74
    .line 75
    move-result-object v0

    .line 76
    invoke-static {v4, v0}, Lbou;->h(ZLjava/lang/Object;)V

    .line 77
    .line 78
    .line 79
    invoke-virtual {p0}, Lard;->h()Z

    .line 80
    .line 81
    .line 82
    move-result v0

    .line 83
    xor-int/2addr v0, v2

    .line 84
    const-string v1, "The parent is closed. Call SurfaceEdge#invalidate() before setting a new provider."

    .line 85
    .line 86
    invoke-static {v0, v1}, Lbou;->i(ZLjava/lang/String;)V

    .line 87
    .line 88
    .line 89
    invoke-virtual {p1}, Lard;->f()V

    .line 90
    .line 91
    .line 92
    :try_start_0
    invoke-virtual {p1}, Lard;->b()Lycb;

    .line 93
    .line 94
    .line 95
    move-result-object v0

    .line 96
    invoke-virtual {p1}, Lard;->h()Z

    .line 97
    .line 98
    .line 99
    move-result v1
    :try_end_0
    .catch Larb; {:try_start_0 .. :try_end_0} :catch_2
    .catch Ljava/lang/RuntimeException; {:try_start_0 .. :try_end_0} :catch_1
    .catch Ljava/lang/Error; {:try_start_0 .. :try_end_0} :catch_0

    .line 100
    if-nez v1, :cond_3

    .line 101
    .line 102
    iput-object p1, p0, Lawo;->p:Lard;

    .line 103
    .line 104
    iget-object v1, p0, Lawo;->o:Lbdi;

    .line 105
    .line 106
    invoke-static {v0, v1}, Laus;->u(Lycb;Lbdi;)V

    .line 107
    .line 108
    .line 109
    invoke-virtual {p0}, Lard;->c()Lycb;

    .line 110
    .line 111
    .line 112
    move-result-object p0

    .line 113
    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 114
    .line 115
    .line 116
    new-instance v0, Lawn;

    .line 117
    .line 118
    const/4 v1, 0x3

    .line 119
    invoke-direct {v0, p1, v1}, Lawn;-><init>(Ljava/lang/Object;I)V

    .line 120
    .line 121
    .line 122
    invoke-static {}, Laul;->a()Ljava/util/concurrent/Executor;

    .line 123
    .line 124
    .line 125
    move-result-object v1

    .line 126
    invoke-interface {p0, v0, v1}, Lycb;->b(Ljava/lang/Runnable;Ljava/util/concurrent/Executor;)V

    .line 127
    .line 128
    .line 129
    iget-object p0, p1, Lard;->k:Lycb;

    .line 130
    .line 131
    invoke-static {p0}, Laus;->p(Lycb;)Lycb;

    .line 132
    .line 133
    .line 134
    move-result-object p0

    .line 135
    invoke-static {}, Laus;->a()Ljava/util/concurrent/ScheduledExecutorService;

    .line 136
    .line 137
    .line 138
    move-result-object p1

    .line 139
    invoke-interface {p0, p2, p1}, Lycb;->b(Ljava/lang/Runnable;Ljava/util/concurrent/Executor;)V

    .line 140
    .line 141
    .line 142
    move v1, v2

    .line 143
    :cond_2
    return v1

    .line 144
    :cond_3
    :try_start_1
    new-instance p0, Larb;

    .line 145
    .line 146
    const-string p2, "The provider is closed."

    .line 147
    .line 148
    invoke-direct {p0, p2, p1}, Larb;-><init>(Ljava/lang/String;Lard;)V

    .line 149
    .line 150
    .line 151
    throw p0
    :try_end_1
    .catch Larb; {:try_start_1 .. :try_end_1} :catch_2
    .catch Ljava/lang/RuntimeException; {:try_start_1 .. :try_end_1} :catch_1
    .catch Ljava/lang/Error; {:try_start_1 .. :try_end_1} :catch_0

    .line 152
    :catch_0
    move-exception p0

    .line 153
    goto :goto_2

    .line 154
    :catch_1
    move-exception p0

    .line 155
    goto :goto_2

    .line 156
    :catch_2
    move-exception p0

    .line 157
    :goto_2
    invoke-virtual {p1}, Lard;->e()V

    .line 158
    .line 159
    .line 160
    throw p0
.end method
