.class final Lrmz;
.super Lacws;
.source "PG"

# interfaces
.implements Lacxw;


# instance fields
.field a:I

.field final synthetic b:Ladds;

.field final synthetic c:Ljava/lang/Object;

.field final synthetic d:Lacxs;

.field final synthetic e:Lrnh;

.field private synthetic f:Ljava/lang/Object;


# direct methods
.method public constructor <init>(Ladds;Ljava/lang/Object;Lacxs;Lrnh;Lacvx;)V
    .locals 0

    .line 1
    iput-object p1, p0, Lrmz;->b:Ladds;

    .line 2
    .line 3
    iput-object p2, p0, Lrmz;->c:Ljava/lang/Object;

    .line 4
    .line 5
    iput-object p3, p0, Lrmz;->d:Lacxs;

    .line 6
    .line 7
    iput-object p4, p0, Lrmz;->e:Lrnh;

    .line 8
    .line 9
    const/4 p1, 0x2

    .line 10
    invoke-direct {p0, p1, p5}, Lacws;-><init>(ILacvx;)V

    .line 11
    .line 12
    .line 13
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
    check-cast p0, Lrmz;

    .line 12
    .line 13
    invoke-virtual {p0, p1}, Lrmz;->b(Ljava/lang/Object;)Ljava/lang/Object;

    .line 14
    .line 15
    .line 16
    move-result-object p0

    .line 17
    return-object p0
.end method

.method public final b(Ljava/lang/Object;)Ljava/lang/Object;
    .locals 5

    .line 1
    sget-object v0, Lacwf;->a:Lacwf;

    .line 2
    .line 3
    iget v1, p0, Lrmz;->a:I

    .line 4
    .line 5
    const/4 v2, 0x0

    .line 6
    const/4 v3, 0x1

    .line 7
    if-eqz v1, :cond_1

    .line 8
    .line 9
    iget-object v4, p0, Lrmz;->f:Ljava/lang/Object;

    .line 10
    .line 11
    check-cast v4, Ladci;

    .line 12
    .line 13
    if-eq v1, v3, :cond_0

    .line 14
    .line 15
    :try_start_0
    invoke-static {p1}, Lacsp;->P(Ljava/lang/Object;)V

    .line 16
    .line 17
    .line 18
    goto :goto_1

    .line 19
    :cond_0
    invoke-static {p1}, Lacsp;->P(Ljava/lang/Object;)V
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 20
    .line 21
    .line 22
    goto :goto_0

    .line 23
    :cond_1
    invoke-static {p1}, Lacsp;->P(Ljava/lang/Object;)V

    .line 24
    .line 25
    .line 26
    iget-object p1, p0, Lrmz;->f:Ljava/lang/Object;

    .line 27
    .line 28
    move-object v4, p1

    .line 29
    check-cast v4, Ladci;

    .line 30
    .line 31
    :try_start_1
    iget-object p1, p0, Lrmz;->b:Ladds;

    .line 32
    .line 33
    if-eqz p1, :cond_2

    .line 34
    .line 35
    invoke-interface {p1}, Ladds;->jO()Z

    .line 36
    .line 37
    .line 38
    move-result v1

    .line 39
    if-eqz v1, :cond_2

    .line 40
    .line 41
    iput-object v4, p0, Lrmz;->f:Ljava/lang/Object;

    .line 42
    .line 43
    iput v3, p0, Lrmz;->a:I

    .line 44
    .line 45
    invoke-interface {p1, p0}, Ladds;->o(Lacvx;)Ljava/lang/Object;

    .line 46
    .line 47
    .line 48
    move-result-object p1

    .line 49
    if-eq p1, v0, :cond_4

    .line 50
    .line 51
    :goto_0
    sget-object p1, Lrnh;->a:Lxhg;

    .line 52
    .line 53
    :cond_2
    iget-object p1, p0, Lrmz;->d:Lacxs;

    .line 54
    .line 55
    iput-object v4, p0, Lrmz;->f:Ljava/lang/Object;

    .line 56
    .line 57
    const/4 v1, 0x2

    .line 58
    iput v1, p0, Lrmz;->a:I

    .line 59
    .line 60
    invoke-interface {p1, p0}, Lacxs;->a(Ljava/lang/Object;)Ljava/lang/Object;

    .line 61
    .line 62
    .line 63
    move-result-object p1
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 64
    if-eq p1, v0, :cond_4

    .line 65
    .line 66
    :goto_1
    invoke-interface {v4}, Ladci;->jF()Lacwc;

    .line 67
    .line 68
    .line 69
    move-result-object p1

    .line 70
    sget-object v0, Ladds;->d:Lcin;

    .line 71
    .line 72
    invoke-interface {p1, v0}, Lacwc;->get(Lacwb;)Lacwa;

    .line 73
    .line 74
    .line 75
    move-result-object p1

    .line 76
    check-cast p1, Ladds;

    .line 77
    .line 78
    iget-object p0, p0, Lrmz;->e:Lrnh;

    .line 79
    .line 80
    monitor-enter p0

    .line 81
    :try_start_2
    invoke-virtual {p0}, Lrnh;->f()Ladds;

    .line 82
    .line 83
    .line 84
    move-result-object v0

    .line 85
    if-ne v0, p1, :cond_3

    .line 86
    .line 87
    iput-object v2, p0, Lrnh;->b:Ladds;
    :try_end_2
    .catchall {:try_start_2 .. :try_end_2} :catchall_1

    .line 88
    .line 89
    :cond_3
    monitor-exit p0

    .line 90
    sget-object v0, Lactx;->a:Lactx;

    .line 91
    .line 92
    :cond_4
    return-object v0

    .line 93
    :catchall_0
    move-exception p1

    .line 94
    invoke-interface {v4}, Ladci;->jF()Lacwc;

    .line 95
    .line 96
    .line 97
    move-result-object v0

    .line 98
    sget-object v1, Ladds;->d:Lcin;

    .line 99
    .line 100
    invoke-interface {v0, v1}, Lacwc;->get(Lacwb;)Lacwa;

    .line 101
    .line 102
    .line 103
    move-result-object v0

    .line 104
    check-cast v0, Ladds;

    .line 105
    .line 106
    iget-object p0, p0, Lrmz;->e:Lrnh;

    .line 107
    .line 108
    monitor-enter p0

    .line 109
    :try_start_3
    invoke-virtual {p0}, Lrnh;->f()Ladds;

    .line 110
    .line 111
    .line 112
    move-result-object v1

    .line 113
    if-ne v1, v0, :cond_5

    .line 114
    .line 115
    iput-object v2, p0, Lrnh;->b:Ladds;
    :try_end_3
    .catchall {:try_start_3 .. :try_end_3} :catchall_1

    .line 116
    .line 117
    goto :goto_2

    .line 118
    :catchall_1
    move-exception p1

    .line 119
    :cond_5
    :goto_2
    monitor-exit p0

    .line 120
    throw p1
.end method

.method public final c(Ljava/lang/Object;Lacvx;)Lacvx;
    .locals 6

    .line 1
    new-instance v0, Lrmz;

    .line 2
    .line 3
    iget-object v1, p0, Lrmz;->b:Ladds;

    .line 4
    .line 5
    iget-object v2, p0, Lrmz;->c:Ljava/lang/Object;

    .line 6
    .line 7
    iget-object v3, p0, Lrmz;->d:Lacxs;

    .line 8
    .line 9
    iget-object v4, p0, Lrmz;->e:Lrnh;

    .line 10
    .line 11
    move-object v5, p2

    .line 12
    invoke-direct/range {v0 .. v5}, Lrmz;-><init>(Ladds;Ljava/lang/Object;Lacxs;Lrnh;Lacvx;)V

    .line 13
    .line 14
    .line 15
    iput-object p1, v0, Lrmz;->f:Ljava/lang/Object;

    .line 16
    .line 17
    return-object v0
.end method
