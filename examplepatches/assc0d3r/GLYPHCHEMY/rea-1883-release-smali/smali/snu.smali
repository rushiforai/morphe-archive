.class public final Lsnu;
.super Lacws;
.source "PG"

# interfaces
.implements Lacxw;


# instance fields
.field private final synthetic $cid:I

.field a:I

.field final synthetic b:Ljava/lang/Object;

.field final synthetic c:Ljava/lang/Object;

.field private synthetic d:Ljava/lang/Object;


# direct methods
.method public constructor <init>(Lacxw;Lbdi;Lacvx;I)V
    .locals 0

    .line 1
    iput p4, p0, Lsnu;->$cid:I

    .line 2
    .line 3
    iput-object p1, p0, Lsnu;->b:Ljava/lang/Object;

    .line 4
    .line 5
    iput-object p2, p0, Lsnu;->c:Ljava/lang/Object;

    .line 6
    .line 7
    const/4 p1, 0x2

    .line 8
    invoke-direct {p0, p1, p3}, Lacws;-><init>(ILacvx;)V

    .line 9
    .line 10
    .line 11
    return-void
.end method

.method public constructor <init>(Ladhd;Lsnt;Lacvx;I)V
    .locals 0

    .line 12
    iput p4, p0, Lsnu;->$cid:I

    iput-object p1, p0, Lsnu;->b:Ljava/lang/Object;

    iput-object p2, p0, Lsnu;->c:Ljava/lang/Object;

    const/4 p1, 0x2

    invoke-direct {p0, p1, p3}, Lacws;-><init>(ILacvx;)V

    return-void
.end method


# virtual methods
.method public final synthetic a(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    .locals 1

    .line 1
    iget v0, p0, Lsnu;->$cid:I

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    check-cast p1, Ladci;

    .line 6
    .line 7
    check-cast p2, Lacvx;

    .line 8
    .line 9
    invoke-virtual {p0, p1, p2}, Lacwm;->c(Ljava/lang/Object;Lacvx;)Lacvx;

    .line 10
    .line 11
    .line 12
    move-result-object p0

    .line 13
    sget-object p1, Lactx;->a:Lactx;

    .line 14
    .line 15
    check-cast p0, Lsnu;

    .line 16
    .line 17
    invoke-virtual {p0, p1}, Lsnu;->b(Ljava/lang/Object;)Ljava/lang/Object;

    .line 18
    .line 19
    .line 20
    move-result-object p0

    .line 21
    goto :goto_0

    .line 22
    :cond_0
    check-cast p1, Ladgp;

    .line 23
    .line 24
    check-cast p2, Lacvx;

    .line 25
    .line 26
    invoke-virtual {p0, p1, p2}, Lacwm;->c(Ljava/lang/Object;Lacvx;)Lacvx;

    .line 27
    .line 28
    .line 29
    move-result-object p0

    .line 30
    sget-object p1, Lactx;->a:Lactx;

    .line 31
    .line 32
    check-cast p0, Lsnu;

    .line 33
    .line 34
    invoke-virtual {p0, p1}, Lsnu;->b(Ljava/lang/Object;)Ljava/lang/Object;

    .line 35
    .line 36
    .line 37
    move-result-object p0

    .line 38
    :goto_0
    return-object p0
.end method

.method public final b(Ljava/lang/Object;)Ljava/lang/Object;
    .locals 7

    .line 1
    iget v0, p0, Lsnu;->$cid:I

    .line 2
    .line 3
    const/4 v1, 0x1

    .line 4
    const/4 v2, 0x0

    .line 5
    if-eqz v0, :cond_1

    .line 6
    .line 7
    iget-object v0, p0, Lsnu;->d:Ljava/lang/Object;

    .line 8
    .line 9
    check-cast v0, Ladci;

    .line 10
    .line 11
    sget-object v3, Lacwf;->a:Lacwf;

    .line 12
    .line 13
    iget v4, p0, Lsnu;->a:I

    .line 14
    .line 15
    if-eqz v4, :cond_0

    .line 16
    .line 17
    :try_start_0
    invoke-static {p1}, Lacsp;->P(Ljava/lang/Object;)V
    :try_end_0
    .catch Ljava/util/concurrent/CancellationException; {:try_start_0 .. :try_end_0} :catch_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 18
    .line 19
    .line 20
    goto :goto_0

    .line 21
    :cond_0
    invoke-static {p1}, Lacsp;->P(Ljava/lang/Object;)V

    .line 22
    .line 23
    .line 24
    :try_start_1
    iget-object p1, p0, Lsnu;->b:Ljava/lang/Object;

    .line 25
    .line 26
    iput-object v2, p0, Lsnu;->d:Ljava/lang/Object;

    .line 27
    .line 28
    iput v1, p0, Lsnu;->a:I

    .line 29
    .line 30
    invoke-interface {p1, v0, p0}, Lacxw;->a(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 31
    .line 32
    .line 33
    move-result-object p1

    .line 34
    if-eq p1, v3, :cond_3

    .line 35
    .line 36
    :goto_0
    iget-object v0, p0, Lsnu;->c:Ljava/lang/Object;

    .line 37
    .line 38
    check-cast v0, Lbdi;

    .line 39
    .line 40
    invoke-virtual {v0, p1}, Lbdi;->b(Ljava/lang/Object;)Z
    :try_end_1
    .catch Ljava/util/concurrent/CancellationException; {:try_start_1 .. :try_end_1} :catch_0
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 41
    .line 42
    .line 43
    goto :goto_1

    .line 44
    :catchall_0
    move-exception p1

    .line 45
    iget-object p0, p0, Lsnu;->c:Ljava/lang/Object;

    .line 46
    .line 47
    check-cast p0, Lbdi;

    .line 48
    .line 49
    invoke-virtual {p0, p1}, Lbdi;->d(Ljava/lang/Throwable;)Z

    .line 50
    .line 51
    .line 52
    goto :goto_1

    .line 53
    :catch_0
    iget-object p0, p0, Lsnu;->c:Ljava/lang/Object;

    .line 54
    .line 55
    check-cast p0, Lbdi;

    .line 56
    .line 57
    invoke-virtual {p0}, Lbdi;->c()Z

    .line 58
    .line 59
    .line 60
    :goto_1
    sget-object v3, Lactx;->a:Lactx;

    .line 61
    .line 62
    goto :goto_3

    .line 63
    :cond_1
    sget-object v3, Lacwf;->a:Lacwf;

    .line 64
    .line 65
    iget v0, p0, Lsnu;->a:I

    .line 66
    .line 67
    if-eqz v0, :cond_2

    .line 68
    .line 69
    iget-object p0, p0, Lsnu;->d:Ljava/lang/Object;

    .line 70
    .line 71
    check-cast p0, Ladds;

    .line 72
    .line 73
    :try_start_2
    invoke-static {p1}, Lacsp;->P(Ljava/lang/Object;)V
    :try_end_2
    .catch Ladgm; {:try_start_2 .. :try_end_2} :catch_2

    .line 74
    .line 75
    .line 76
    goto :goto_2

    .line 77
    :cond_2
    invoke-static {p1}, Lacsp;->P(Ljava/lang/Object;)V

    .line 78
    .line 79
    .line 80
    iget-object p1, p0, Lsnu;->d:Ljava/lang/Object;

    .line 81
    .line 82
    check-cast p1, Ladgp;

    .line 83
    .line 84
    iget-object v0, p0, Lsnu;->c:Ljava/lang/Object;

    .line 85
    .line 86
    new-instance v4, Lrkp;

    .line 87
    .line 88
    check-cast v0, Lsnt;

    .line 89
    .line 90
    const/16 v5, 0x8

    .line 91
    .line 92
    invoke-direct {v4, v0, p1, v2, v5}, Lrkp;-><init>(Lsnt;Ladgp;Lacvx;I)V

    .line 93
    .line 94
    .line 95
    const/4 v0, 0x4

    .line 96
    invoke-static {p1, v2, v0, v4, v1}, Lacyz;->n(Ladci;Lacwc;ILacxw;I)Ladds;

    .line 97
    .line 98
    .line 99
    move-result-object v0

    .line 100
    :try_start_3
    iget-object v4, p0, Lsnu;->b:Ljava/lang/Object;

    .line 101
    .line 102
    new-instance v6, Lbsw;

    .line 103
    .line 104
    invoke-direct {v6, p1, v5}, Lbsw;-><init>(Ljava/lang/Object;I)V

    .line 105
    .line 106
    .line 107
    iput-object v0, p0, Lsnu;->d:Ljava/lang/Object;

    .line 108
    .line 109
    iput v1, p0, Lsnu;->a:I

    .line 110
    .line 111
    invoke-interface {v4, v6, p0}, Ladhd;->jS(Ladhe;Lacvx;)Ljava/lang/Object;

    .line 112
    .line 113
    .line 114
    move-result-object p0
    :try_end_3
    .catch Ladgm; {:try_start_3 .. :try_end_3} :catch_1

    .line 115
    if-eq p0, v3, :cond_3

    .line 116
    .line 117
    :catch_1
    move-object p0, v0

    .line 118
    :catch_2
    :goto_2
    invoke-interface {p0, v2}, Ladds;->t(Ljava/util/concurrent/CancellationException;)V

    .line 119
    .line 120
    .line 121
    sget-object v3, Lactx;->a:Lactx;

    .line 122
    .line 123
    :cond_3
    :goto_3
    return-object v3
.end method

.method public final c(Ljava/lang/Object;Lacvx;)Lacvx;
    .locals 3

    .line 1
    iget v0, p0, Lsnu;->$cid:I

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    new-instance v0, Lsnu;

    .line 6
    .line 7
    iget-object v1, p0, Lsnu;->b:Ljava/lang/Object;

    .line 8
    .line 9
    iget-object p0, p0, Lsnu;->c:Ljava/lang/Object;

    .line 10
    .line 11
    check-cast p0, Lbdi;

    .line 12
    .line 13
    const/4 v2, 0x1

    .line 14
    invoke-direct {v0, v1, p0, p2, v2}, Lsnu;-><init>(Lacxw;Lbdi;Lacvx;I)V

    .line 15
    .line 16
    .line 17
    iput-object p1, v0, Lsnu;->d:Ljava/lang/Object;

    .line 18
    .line 19
    goto :goto_0

    .line 20
    :cond_0
    new-instance v0, Lsnu;

    .line 21
    .line 22
    iget-object v1, p0, Lsnu;->b:Ljava/lang/Object;

    .line 23
    .line 24
    iget-object p0, p0, Lsnu;->c:Ljava/lang/Object;

    .line 25
    .line 26
    check-cast p0, Lsnt;

    .line 27
    .line 28
    const/4 v2, 0x0

    .line 29
    invoke-direct {v0, v1, p0, p2, v2}, Lsnu;-><init>(Ladhd;Lsnt;Lacvx;I)V

    .line 30
    .line 31
    .line 32
    iput-object p1, v0, Lsnu;->d:Ljava/lang/Object;

    .line 33
    .line 34
    :goto_0
    return-object v0
.end method
