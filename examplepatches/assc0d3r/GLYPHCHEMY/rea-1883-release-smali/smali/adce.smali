.class public final Ladce;
.super Ljava/lang/Object;
.source "PG"


# direct methods
.method public static final a(Lacwc;Lacwc;)Lacwc;
    .locals 2

    .line 1
    invoke-static {p1}, Ladce;->d(Lacwc;)Z

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    if-nez v0, :cond_0

    .line 6
    .line 7
    invoke-interface {p0, p1}, Lacwc;->plus(Lacwc;)Lacwc;

    .line 8
    .line 9
    .line 10
    move-result-object p0

    .line 11
    goto :goto_0

    .line 12
    :cond_0
    new-instance v0, Lfvq;

    .line 13
    .line 14
    const/16 v1, 0x8

    .line 15
    .line 16
    invoke-direct {v0, v1}, Lfvq;-><init>(I)V

    .line 17
    .line 18
    .line 19
    invoke-interface {p1, p0, v0}, Lacwc;->fold(Ljava/lang/Object;Lacxw;)Ljava/lang/Object;

    .line 20
    .line 21
    .line 22
    move-result-object p0

    .line 23
    check-cast p0, Lacwc;

    .line 24
    .line 25
    :goto_0
    return-object p0
.end method

.method public static final b(Ladci;Lacwc;)Lacwc;
    .locals 2

    .line 1
    invoke-interface {p0}, Ladci;->jF()Lacwc;

    .line 2
    .line 3
    .line 4
    move-result-object p0

    .line 5
    sget-object v0, Lacwd;->a:Lacwd;

    .line 6
    .line 7
    if-eq p1, v0, :cond_0

    .line 8
    .line 9
    invoke-static {p1}, Ladce;->d(Lacwc;)Z

    .line 10
    .line 11
    .line 12
    move-result v0

    .line 13
    if-eqz v0, :cond_0

    .line 14
    .line 15
    new-instance v0, Lacyx;

    .line 16
    .line 17
    invoke-direct {v0}, Ljava/lang/Object;-><init>()V

    .line 18
    .line 19
    .line 20
    iput-object p1, v0, Lacyx;->a:Ljava/lang/Object;

    .line 21
    .line 22
    new-instance p1, Lkmn;

    .line 23
    .line 24
    const/4 v1, 0x4

    .line 25
    invoke-direct {p1, v0, v1}, Lkmn;-><init>(Ljava/lang/Object;I)V

    .line 26
    .line 27
    .line 28
    invoke-interface {p0, p0, p1}, Lacwc;->fold(Ljava/lang/Object;Lacxw;)Ljava/lang/Object;

    .line 29
    .line 30
    .line 31
    move-result-object p0

    .line 32
    check-cast p0, Lacwc;

    .line 33
    .line 34
    iget-object p1, v0, Lacyx;->a:Ljava/lang/Object;

    .line 35
    .line 36
    check-cast p1, Lacwc;

    .line 37
    .line 38
    new-instance v0, Lacvz;

    .line 39
    .line 40
    invoke-direct {v0, v1}, Lacvz;-><init>(I)V

    .line 41
    .line 42
    .line 43
    invoke-interface {p1, p0, v0}, Lacwc;->fold(Ljava/lang/Object;Lacxw;)Ljava/lang/Object;

    .line 44
    .line 45
    .line 46
    move-result-object p0

    .line 47
    check-cast p0, Lacwc;

    .line 48
    .line 49
    goto :goto_0

    .line 50
    :cond_0
    new-instance v0, Lacvz;

    .line 51
    .line 52
    const/4 v1, 0x3

    .line 53
    invoke-direct {v0, v1}, Lacvz;-><init>(I)V

    .line 54
    .line 55
    .line 56
    invoke-interface {p0, p0, v0}, Lacwc;->fold(Ljava/lang/Object;Lacxw;)Ljava/lang/Object;

    .line 57
    .line 58
    .line 59
    move-result-object p0

    .line 60
    check-cast p0, Lacwc;

    .line 61
    .line 62
    invoke-interface {p0, p1}, Lacwc;->plus(Lacwc;)Lacwc;

    .line 63
    .line 64
    .line 65
    move-result-object p0

    .line 66
    :goto_0
    sget-boolean p1, Ladck;->a:Z

    .line 67
    .line 68
    if-eqz p1, :cond_1

    .line 69
    .line 70
    new-instance p1, Ladcg;

    .line 71
    .line 72
    sget-object v0, Ladck;->c:Ljava/util/concurrent/atomic/AtomicLong;

    .line 73
    .line 74
    invoke-virtual {v0}, Ljava/util/concurrent/atomic/AtomicLong;->incrementAndGet()J

    .line 75
    .line 76
    .line 77
    move-result-wide v0

    .line 78
    invoke-direct {p1, v0, v1}, Ladcg;-><init>(J)V

    .line 79
    .line 80
    .line 81
    invoke-interface {p0, p1}, Lacwc;->plus(Lacwc;)Lacwc;

    .line 82
    .line 83
    .line 84
    move-result-object p1

    .line 85
    goto :goto_1

    .line 86
    :cond_1
    move-object p1, p0

    .line 87
    :goto_1
    sget-object v0, Ladcx;->a:Ladcf;

    .line 88
    .line 89
    if-eq p0, v0, :cond_2

    .line 90
    .line 91
    sget-object v1, Lacvy;->b:Lcin;

    .line 92
    .line 93
    invoke-interface {p0, v1}, Lacwc;->get(Lacwb;)Lacwa;

    .line 94
    .line 95
    .line 96
    move-result-object p0

    .line 97
    if-nez p0, :cond_2

    .line 98
    .line 99
    invoke-interface {p1, v0}, Lacwc;->plus(Lacwc;)Lacwc;

    .line 100
    .line 101
    .line 102
    move-result-object p1

    .line 103
    :cond_2
    return-object p1
.end method

.method public static final c(Lacvx;Lacwc;Ljava/lang/Object;)Ladfi;
    .locals 2

    .line 1
    instance-of v0, p0, Lacwp;

    .line 2
    .line 3
    const/4 v1, 0x0

    .line 4
    if-eqz v0, :cond_3

    .line 5
    .line 6
    sget-object v0, Ladfj;->a:Ladfj;

    .line 7
    .line 8
    invoke-interface {p1, v0}, Lacwc;->get(Lacwb;)Lacwa;

    .line 9
    .line 10
    .line 11
    move-result-object v0

    .line 12
    if-eqz v0, :cond_3

    .line 13
    .line 14
    check-cast p0, Lacwp;

    .line 15
    .line 16
    :goto_0
    if-eqz p0, :cond_0

    .line 17
    .line 18
    instance-of v0, p0, Ladcu;

    .line 19
    .line 20
    if-nez v0, :cond_1

    .line 21
    .line 22
    instance-of v0, p0, Ladey;

    .line 23
    .line 24
    if-nez v0, :cond_1

    .line 25
    .line 26
    :cond_0
    invoke-interface {p0}, Lacwp;->do()Lacwp;

    .line 27
    .line 28
    .line 29
    move-result-object p0

    .line 30
    if-eqz p0, :cond_1

    .line 31
    .line 32
    instance-of v0, p0, Ladfi;

    .line 33
    .line 34
    if-eqz v0, :cond_2

    .line 35
    .line 36
    move-object v1, p0

    .line 37
    check-cast v1, Ladfi;

    .line 38
    .line 39
    :cond_1
    if-eqz v1, :cond_3

    .line 40
    .line 41
    invoke-virtual {v1, p1, p2}, Ladfi;->X(Lacwc;Ljava/lang/Object;)V

    .line 42
    .line 43
    .line 44
    goto :goto_1

    .line 45
    :cond_2
    goto :goto_0

    .line 46
    :cond_3
    :goto_1
    return-object v1
.end method

.method private static final d(Lacwc;)Z
    .locals 3

    .line 1
    if-eqz p0, :cond_1

    .line 2
    .line 3
    instance-of v0, p0, Ladcc;

    .line 4
    .line 5
    if-eqz v0, :cond_0

    .line 6
    .line 7
    const/4 p0, 0x1

    .line 8
    goto :goto_0

    .line 9
    :cond_0
    instance-of v0, p0, Lacwa;

    .line 10
    .line 11
    if-eqz v0, :cond_1

    .line 12
    .line 13
    const/4 p0, 0x0

    .line 14
    goto :goto_0

    .line 15
    :cond_1
    sget-object v0, Ljava/lang/Boolean;->FALSE:Ljava/lang/Boolean;

    .line 16
    .line 17
    new-instance v1, Lacvz;

    .line 18
    .line 19
    const/4 v2, 0x2

    .line 20
    invoke-direct {v1, v2}, Lacvz;-><init>(I)V

    .line 21
    .line 22
    .line 23
    invoke-interface {p0, v0, v1}, Lacwc;->fold(Ljava/lang/Object;Lacxw;)Ljava/lang/Object;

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
    :goto_0
    return p0
.end method
