.class public final Lozr;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lozp;
.implements Lozo;
.implements Lqlj;


# instance fields
.field public a:Lwze;

.field private final b:Lozo;

.field private c:Lozp;

.field private final d:Lqki;


# direct methods
.method public constructor <init>(Lozo;)V
    .locals 1

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    const/4 v0, 0x0

    .line 5
    iput-object v0, p0, Lozr;->c:Lozp;

    .line 6
    .line 7
    sget-object v0, Lxei;->b:Lwze;

    .line 8
    .line 9
    iput-object v0, p0, Lozr;->a:Lwze;

    .line 10
    .line 11
    new-instance v0, Lozq;

    .line 12
    .line 13
    invoke-direct {v0, p0}, Lozq;-><init>(Lozr;)V

    .line 14
    .line 15
    .line 16
    iput-object v0, p0, Lozr;->d:Lqki;

    .line 17
    .line 18
    iput-object p1, p0, Lozr;->b:Lozo;

    .line 19
    .line 20
    return-void
.end method

.method public static k(Lpgc;)Z
    .locals 2

    .line 1
    iget-object v0, p0, Lpgc;->i:Lpgb;

    .line 2
    .line 3
    sget-object v1, Lpgb;->f:Lpgb;

    .line 4
    .line 5
    if-ne v0, v1, :cond_0

    .line 6
    .line 7
    const-string v0, "model_interface"

    .line 8
    .line 9
    const-class v1, Ljava/lang/Class;

    .line 10
    .line 11
    invoke-virtual {p0, v0, v1}, Lpgc;->e(Ljava/lang/String;Ljava/lang/Class;)Ljava/lang/Object;

    .line 12
    .line 13
    .line 14
    move-result-object p0

    .line 15
    const-class v0, Lozp;

    .line 16
    .line 17
    invoke-static {p0, v0}, Lj$/util/Objects;->equals(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 18
    .line 19
    .line 20
    move-result p0

    .line 21
    if-eqz p0, :cond_0

    .line 22
    .line 23
    const/4 p0, 0x1

    .line 24
    goto :goto_0

    .line 25
    :cond_0
    const/4 p0, 0x0

    .line 26
    :goto_0
    return p0
.end method


# virtual methods
.method public final a()V
    .locals 0

    .line 1
    iget-object p0, p0, Lozr;->b:Lozo;

    .line 2
    .line 3
    invoke-interface {p0}, Lozo;->a()V

    .line 4
    .line 5
    .line 6
    return-void
.end method

.method public final b(Ljava/lang/String;)V
    .locals 0

    .line 1
    iget-object p0, p0, Lozr;->b:Lozo;

    .line 2
    .line 3
    invoke-interface {p0, p1}, Lozo;->b(Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    return-void
.end method

.method public final c(Lojj;)V
    .locals 0

    .line 1
    iget-object p0, p0, Lozr;->b:Lozo;

    .line 2
    .line 3
    invoke-interface {p0, p1}, Lozo;->c(Lojj;)V

    .line 4
    .line 5
    .line 6
    return-void
.end method

.method public final synthetic close()V
    .locals 0

    .line 1
    invoke-static {p0}, Lpjh;->cn(Lqlj;)V

    .line 2
    .line 3
    .line 4
    return-void
.end method

.method public final d(Lozp;)V
    .locals 1

    .line 1
    iget-object v0, p0, Lozr;->c:Lozp;

    .line 2
    .line 3
    if-ne v0, p1, :cond_0

    .line 4
    .line 5
    const/4 v0, 0x0

    .line 6
    iput-object v0, p0, Lozr;->c:Lozp;

    .line 7
    .line 8
    :cond_0
    iget-object p0, p0, Lozr;->b:Lozo;

    .line 9
    .line 10
    invoke-interface {p0, p1}, Lozo;->d(Lozp;)V

    .line 11
    .line 12
    .line 13
    const/16 p1, -0x27e5

    .line 14
    .line 15
    sget-object v0, Ljava/lang/Boolean;->FALSE:Ljava/lang/Boolean;

    .line 16
    .line 17
    invoke-static {p1, v0}, Lojj;->e(ILjava/lang/Object;)Lojj;

    .line 18
    .line 19
    .line 20
    move-result-object p1

    .line 21
    invoke-interface {p0, p1}, Lozo;->c(Lojj;)V

    .line 22
    .line 23
    .line 24
    return-void
.end method

.method public final e(Ljava/lang/String;)V
    .locals 0

    .line 1
    iget-object p0, p0, Lozr;->b:Lozo;

    .line 2
    .line 3
    invoke-interface {p0, p1}, Lozo;->e(Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    return-void
.end method

.method public final f(Lojj;)Z
    .locals 0

    .line 1
    iget-object p0, p0, Lozr;->b:Lozo;

    .line 2
    .line 3
    invoke-interface {p0, p1}, Lozo;->f(Lojj;)Z

    .line 4
    .line 5
    .line 6
    move-result p0

    .line 7
    return p0
.end method

.method public final g()V
    .locals 0

    .line 1
    iget-object p0, p0, Lozr;->b:Lozo;

    .line 2
    .line 3
    invoke-interface {p0}, Lozo;->g()V

    .line 4
    .line 5
    .line 6
    return-void
.end method

.method public final h(Lozp;)V
    .locals 2

    .line 1
    iget-object v0, p0, Lozr;->c:Lozp;

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    if-eq v0, p1, :cond_0

    .line 6
    .line 7
    sget-object v1, Lpgb;->h:Lpgb;

    .line 8
    .line 9
    invoke-static {v1}, Lpgc;->a(Lpgb;)Lpgc;

    .line 10
    .line 11
    .line 12
    move-result-object v1

    .line 13
    invoke-interface {v0, v1}, Lozp;->hZ(Lpgc;)V

    .line 14
    .line 15
    .line 16
    :cond_0
    iput-object p1, p0, Lozr;->c:Lozp;

    .line 17
    .line 18
    iget-object p0, p0, Lozr;->b:Lozo;

    .line 19
    .line 20
    const/16 p1, -0x27e5

    .line 21
    .line 22
    sget-object v0, Ljava/lang/Boolean;->TRUE:Ljava/lang/Boolean;

    .line 23
    .line 24
    invoke-static {p1, v0}, Lojj;->e(ILjava/lang/Object;)Lojj;

    .line 25
    .line 26
    .line 27
    move-result-object p1

    .line 28
    invoke-interface {p0, p1}, Lozo;->c(Lojj;)V

    .line 29
    .line 30
    .line 31
    return-void
.end method

.method public final hY()V
    .locals 1

    .line 1
    iget-object v0, p0, Lozr;->c:Lozp;

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    invoke-interface {v0}, Lozp;->hY()V

    .line 6
    .line 7
    .line 8
    iget-object v0, p0, Lozr;->c:Lozp;

    .line 9
    .line 10
    invoke-virtual {p0, v0}, Lozr;->d(Lozp;)V

    .line 11
    .line 12
    .line 13
    const/4 v0, 0x0

    .line 14
    iput-object v0, p0, Lozr;->c:Lozp;

    .line 15
    .line 16
    :cond_0
    return-void
.end method

.method public final hZ(Lpgc;)V
    .locals 0

    .line 1
    iget-object p0, p0, Lozr;->c:Lozp;

    .line 2
    .line 3
    if-eqz p0, :cond_0

    .line 4
    .line 5
    invoke-interface {p0, p1}, Lozp;->hZ(Lpgc;)V

    .line 6
    .line 7
    .line 8
    :cond_0
    return-void
.end method

.method public final i()V
    .locals 1

    .line 1
    sget-object v0, Lyav;->a:Lyav;

    .line 2
    .line 3
    invoke-virtual {p0, v0}, Lozr;->j(Ljava/util/concurrent/Executor;)V

    .line 4
    .line 5
    .line 6
    return-void
.end method

.method public final ia(Lojj;)Z
    .locals 5

    .line 1
    iget-object v0, p0, Lozr;->c:Lozp;

    .line 2
    .line 3
    iget-object v1, p0, Lozr;->a:Lwze;

    .line 4
    .line 5
    if-eqz v0, :cond_4

    .line 6
    .line 7
    invoke-virtual {v1}, Lwze;->d()Lwyn;

    .line 8
    .line 9
    .line 10
    move-result-object v0

    .line 11
    invoke-virtual {v0}, Lwyn;->k()Lxfo;

    .line 12
    .line 13
    .line 14
    move-result-object v0

    .line 15
    :goto_0
    invoke-interface {v0}, Ljava/util/Iterator;->hasNext()Z

    .line 16
    .line 17
    .line 18
    move-result v1

    .line 19
    if-eqz v1, :cond_3

    .line 20
    .line 21
    invoke-interface {v0}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 22
    .line 23
    .line 24
    move-result-object v1

    .line 25
    check-cast v1, Lozp;

    .line 26
    .line 27
    iget-object v2, p0, Lozr;->c:Lozp;

    .line 28
    .line 29
    if-eq v1, v2, :cond_2

    .line 30
    .line 31
    invoke-interface {v1, p1}, Lozp;->id(Lojj;)Z

    .line 32
    .line 33
    .line 34
    move-result v2

    .line 35
    if-eqz v2, :cond_2

    .line 36
    .line 37
    invoke-virtual {v1}, Ljava/lang/Object;->getClass()Ljava/lang/Class;

    .line 38
    .line 39
    .line 40
    move-result-object v1

    .line 41
    iget-object v2, p0, Lozr;->c:Lozp;

    .line 42
    .line 43
    if-eqz v2, :cond_0

    .line 44
    .line 45
    invoke-interface {v2}, Lozp;->hY()V

    .line 46
    .line 47
    .line 48
    :cond_0
    iget-object v2, p0, Lozr;->a:Lwze;

    .line 49
    .line 50
    invoke-virtual {v2}, Lwze;->d()Lwyn;

    .line 51
    .line 52
    .line 53
    move-result-object v2

    .line 54
    invoke-virtual {v2}, Lwyn;->k()Lxfo;

    .line 55
    .line 56
    .line 57
    move-result-object v2

    .line 58
    :goto_1
    invoke-interface {v2}, Ljava/util/Iterator;->hasNext()Z

    .line 59
    .line 60
    .line 61
    move-result v3

    .line 62
    if-eqz v3, :cond_2

    .line 63
    .line 64
    invoke-interface {v2}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 65
    .line 66
    .line 67
    move-result-object v3

    .line 68
    check-cast v3, Lozp;

    .line 69
    .line 70
    invoke-virtual {v3}, Ljava/lang/Object;->getClass()Ljava/lang/Class;

    .line 71
    .line 72
    .line 73
    move-result-object v4

    .line 74
    invoke-virtual {v4, v1}, Ljava/lang/Object;->equals(Ljava/lang/Object;)Z

    .line 75
    .line 76
    .line 77
    move-result v4

    .line 78
    if-eqz v4, :cond_1

    .line 79
    .line 80
    invoke-virtual {p0, v3}, Lozr;->h(Lozp;)V

    .line 81
    .line 82
    .line 83
    goto :goto_2

    .line 84
    :cond_1
    goto :goto_1

    .line 85
    :cond_2
    :goto_2
    goto :goto_0

    .line 86
    :cond_3
    iget-object v0, p0, Lozr;->c:Lozp;

    .line 87
    .line 88
    invoke-interface {v0, p1}, Lozp;->ia(Lojj;)Z

    .line 89
    .line 90
    .line 91
    move-result p1

    .line 92
    if-nez p1, :cond_7

    .line 93
    .line 94
    invoke-virtual {p0, v0}, Lozr;->d(Lozp;)V

    .line 95
    .line 96
    .line 97
    goto :goto_4

    .line 98
    :cond_4
    invoke-virtual {v1}, Lwze;->d()Lwyn;

    .line 99
    .line 100
    .line 101
    move-result-object v0

    .line 102
    invoke-virtual {v0}, Lwyn;->k()Lxfo;

    .line 103
    .line 104
    .line 105
    move-result-object v0

    .line 106
    :goto_3
    invoke-interface {v0}, Ljava/util/Iterator;->hasNext()Z

    .line 107
    .line 108
    .line 109
    move-result v1

    .line 110
    if-eqz v1, :cond_6

    .line 111
    .line 112
    invoke-interface {v0}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 113
    .line 114
    .line 115
    move-result-object v1

    .line 116
    check-cast v1, Lozp;

    .line 117
    .line 118
    invoke-interface {v1, p1}, Lozp;->ic(Lojj;)Z

    .line 119
    .line 120
    .line 121
    move-result v2

    .line 122
    if-eqz v2, :cond_5

    .line 123
    .line 124
    invoke-interface {v1, p1}, Lozp;->ia(Lojj;)Z

    .line 125
    .line 126
    .line 127
    move-result p1

    .line 128
    if-eqz p1, :cond_7

    .line 129
    .line 130
    invoke-virtual {p0, v1}, Lozr;->h(Lozp;)V

    .line 131
    .line 132
    .line 133
    goto :goto_4

    .line 134
    :cond_5
    goto :goto_3

    .line 135
    :cond_6
    const/4 p1, 0x0

    .line 136
    :cond_7
    :goto_4
    return p1
.end method

.method public final ib()Z
    .locals 0

    .line 1
    iget-object p0, p0, Lozr;->c:Lozp;

    .line 2
    .line 3
    if-eqz p0, :cond_0

    .line 4
    .line 5
    invoke-interface {p0}, Lozp;->ib()Z

    .line 6
    .line 7
    .line 8
    move-result p0

    .line 9
    if-eqz p0, :cond_0

    .line 10
    .line 11
    const/4 p0, 0x1

    .line 12
    goto :goto_0

    .line 13
    :cond_0
    const/4 p0, 0x0

    .line 14
    :goto_0
    return p0
.end method

.method public final ic(Lojj;)Z
    .locals 1

    .line 1
    iget-object v0, p0, Lozr;->c:Lozp;

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    invoke-interface {v0, p1}, Lozp;->ic(Lojj;)Z

    .line 6
    .line 7
    .line 8
    move-result p0

    .line 9
    goto :goto_1

    .line 10
    :cond_0
    iget-object p0, p0, Lozr;->a:Lwze;

    .line 11
    .line 12
    invoke-virtual {p0}, Lwze;->d()Lwyn;

    .line 13
    .line 14
    .line 15
    move-result-object p0

    .line 16
    invoke-virtual {p0}, Lwyn;->k()Lxfo;

    .line 17
    .line 18
    .line 19
    move-result-object p0

    .line 20
    :goto_0
    invoke-interface {p0}, Ljava/util/Iterator;->hasNext()Z

    .line 21
    .line 22
    .line 23
    move-result v0

    .line 24
    if-eqz v0, :cond_2

    .line 25
    .line 26
    invoke-interface {p0}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 27
    .line 28
    .line 29
    move-result-object v0

    .line 30
    check-cast v0, Lozp;

    .line 31
    .line 32
    invoke-interface {v0, p1}, Lozp;->ic(Lojj;)Z

    .line 33
    .line 34
    .line 35
    move-result v0

    .line 36
    if-eqz v0, :cond_1

    .line 37
    .line 38
    const/4 p0, 0x1

    .line 39
    goto :goto_1

    .line 40
    :cond_1
    goto :goto_0

    .line 41
    :cond_2
    const/4 p0, 0x0

    .line 42
    :goto_1
    return p0
.end method

.method public final synthetic id(Lojj;)Z
    .locals 0

    .line 1
    const/4 p0, 0x0

    .line 2
    return p0
.end method

.method public final j(Ljava/util/concurrent/Executor;)V
    .locals 0

    .line 1
    iget-object p0, p0, Lozr;->d:Lqki;

    .line 2
    .line 3
    invoke-virtual {p0, p1}, Lqki;->c(Ljava/util/concurrent/Executor;)V

    .line 4
    .line 5
    .line 6
    return-void
.end method

.method public final onClosing()V
    .locals 4

    .line 1
    iget-object v0, p0, Lozr;->c:Lozp;

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    sget-object v1, Lpgb;->f:Lpgb;

    .line 6
    .line 7
    new-instance v2, Lwza;

    .line 8
    .line 9
    const/4 v3, 0x4

    .line 10
    invoke-direct {v2, v3}, Lwza;-><init>(I)V

    .line 11
    .line 12
    .line 13
    invoke-static {v1, v2}, Lpjh;->k(Lpgb;Lwza;)Lpgc;

    .line 14
    .line 15
    .line 16
    move-result-object v1

    .line 17
    invoke-interface {v0, v1}, Lozp;->hZ(Lpgc;)V

    .line 18
    .line 19
    .line 20
    const/4 v0, 0x0

    .line 21
    iput-object v0, p0, Lozr;->c:Lozp;

    .line 22
    .line 23
    :cond_0
    sget-object v0, Lxei;->b:Lwze;

    .line 24
    .line 25
    iput-object v0, p0, Lozr;->a:Lwze;

    .line 26
    .line 27
    iget-object p0, p0, Lozr;->d:Lqki;

    .line 28
    .line 29
    invoke-virtual {p0}, Lqki;->d()V

    .line 30
    .line 31
    .line 32
    return-void
.end method
