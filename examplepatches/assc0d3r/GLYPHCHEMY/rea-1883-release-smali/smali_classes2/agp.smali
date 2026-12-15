.class final Lagp;
.super Lacws;
.source "PG"

# interfaces
.implements Lacxw;


# instance fields
.field a:Ljava/lang/Object;

.field b:Ljava/lang/Object;

.field c:I

.field final synthetic d:Lacxw;

.field final synthetic e:Lsl;

.field private synthetic f:Ljava/lang/Object;


# direct methods
.method public constructor <init>(Lsl;Lacxw;Lacvx;)V
    .locals 0

    .line 1
    iput-object p1, p0, Lagp;->e:Lsl;

    .line 2
    .line 3
    iput-object p2, p0, Lagp;->d:Lacxw;

    .line 4
    .line 5
    const/4 p1, 0x2

    .line 6
    invoke-direct {p0, p1, p3}, Lacws;-><init>(ILacvx;)V

    .line 7
    .line 8
    .line 9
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
    check-cast p0, Lagp;

    .line 12
    .line 13
    invoke-virtual {p0, p1}, Lagp;->b(Ljava/lang/Object;)Ljava/lang/Object;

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
    iget-object v0, p0, Lagp;->f:Ljava/lang/Object;

    .line 2
    .line 3
    check-cast v0, Ladci;

    .line 4
    .line 5
    sget-object v1, Lacwf;->a:Lacwf;

    .line 6
    .line 7
    iget v2, p0, Lagp;->c:I

    .line 8
    .line 9
    const/4 v3, 0x1

    .line 10
    const/4 v4, 0x0

    .line 11
    if-eqz v2, :cond_1

    .line 12
    .line 13
    if-eq v2, v3, :cond_0

    .line 14
    .line 15
    iget-object p0, p0, Lagp;->a:Ljava/lang/Object;

    .line 16
    .line 17
    :try_start_0
    invoke-static {p1}, Lacsp;->P(Ljava/lang/Object;)V
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 18
    .line 19
    .line 20
    goto :goto_0

    .line 21
    :catchall_0
    move-exception p1

    .line 22
    goto :goto_1

    .line 23
    :cond_0
    iget-object v0, p0, Lagp;->b:Ljava/lang/Object;

    .line 24
    .line 25
    iget-object v2, p0, Lagp;->a:Ljava/lang/Object;

    .line 26
    .line 27
    invoke-static {p1}, Lacsp;->P(Ljava/lang/Object;)V

    .line 28
    .line 29
    .line 30
    :try_start_1
    iput-object v4, p0, Lagp;->f:Ljava/lang/Object;

    .line 31
    .line 32
    iput-object v2, p0, Lagp;->a:Ljava/lang/Object;

    .line 33
    .line 34
    iput-object v4, p0, Lagp;->b:Ljava/lang/Object;

    .line 35
    .line 36
    const/4 p1, 0x2

    .line 37
    iput p1, p0, Lagp;->c:I

    .line 38
    .line 39
    invoke-static {v0, p0}, Ladcl;->f(Lacxw;Lacvx;)Ljava/lang/Object;

    .line 40
    .line 41
    .line 42
    move-result-object p0
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_1

    .line 43
    if-eq p0, v1, :cond_2

    .line 44
    .line 45
    move-object p0, v2

    .line 46
    :goto_0
    check-cast p0, Ladno;

    .line 47
    .line 48
    invoke-virtual {p0}, Ladno;->d()V

    .line 49
    .line 50
    .line 51
    sget-object v1, Lactx;->a:Lactx;

    .line 52
    .line 53
    goto :goto_2

    .line 54
    :catchall_1
    move-exception p0

    .line 55
    move-object p1, p0

    .line 56
    move-object p0, v2

    .line 57
    :goto_1
    check-cast p0, Ladno;

    .line 58
    .line 59
    invoke-virtual {p0}, Ladno;->d()V

    .line 60
    .line 61
    .line 62
    throw p1

    .line 63
    :cond_1
    invoke-static {p1}, Lacsp;->P(Ljava/lang/Object;)V

    .line 64
    .line 65
    .line 66
    invoke-static {v0}, Ladcl;->k(Ladci;)V

    .line 67
    .line 68
    .line 69
    iget-object p1, p0, Lagp;->e:Lsl;

    .line 70
    .line 71
    iget-object v0, p0, Lagp;->d:Lacxw;

    .line 72
    .line 73
    iput-object v4, p0, Lagp;->f:Ljava/lang/Object;

    .line 74
    .line 75
    iget-object p1, p1, Lsl;->a:Ljava/lang/Object;

    .line 76
    .line 77
    iput-object p1, p0, Lagp;->a:Ljava/lang/Object;

    .line 78
    .line 79
    iput-object v0, p0, Lagp;->b:Ljava/lang/Object;

    .line 80
    .line 81
    iput v3, p0, Lagp;->c:I

    .line 82
    .line 83
    sget-object v0, Lago;->a:Lago;

    .line 84
    .line 85
    invoke-static {v0, p1, p0}, Lzws;->A(Lacxw;Ljava/lang/Object;Lacvx;)Ljava/lang/Object;

    .line 86
    .line 87
    .line 88
    move-result-object p1

    .line 89
    if-eq p1, v1, :cond_2

    .line 90
    .line 91
    invoke-static {p0}, Lzws;->D(Lacvx;)Lacvx;

    .line 92
    .line 93
    .line 94
    move-result-object p0

    .line 95
    sget-object p1, Lactx;->a:Lactx;

    .line 96
    .line 97
    invoke-interface {p0, p1}, Lacvx;->dp(Ljava/lang/Object;)V

    .line 98
    .line 99
    .line 100
    :cond_2
    :goto_2
    return-object v1
.end method

.method public final c(Ljava/lang/Object;Lacvx;)Lacvx;
    .locals 2

    .line 1
    new-instance v0, Lagp;

    .line 2
    .line 3
    iget-object v1, p0, Lagp;->e:Lsl;

    .line 4
    .line 5
    iget-object p0, p0, Lagp;->d:Lacxw;

    .line 6
    .line 7
    invoke-direct {v0, v1, p0, p2}, Lagp;-><init>(Lsl;Lacxw;Lacvx;)V

    .line 8
    .line 9
    .line 10
    iput-object p1, v0, Lagp;->f:Ljava/lang/Object;

    .line 11
    .line 12
    return-object v0
.end method
