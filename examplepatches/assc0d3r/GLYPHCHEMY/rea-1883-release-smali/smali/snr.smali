.class final Lsnr;
.super Lacws;
.source "PG"

# interfaces
.implements Lacxw;


# instance fields
.field a:Ljava/lang/Object;

.field b:Ljava/lang/Object;

.field c:Ljava/lang/Object;

.field d:I

.field final synthetic e:Lsns;

.field final synthetic f:Lacxs;


# direct methods
.method public constructor <init>(Lsns;Lacxs;Lacvx;)V
    .locals 0

    .line 1
    iput-object p1, p0, Lsnr;->e:Lsns;

    .line 2
    .line 3
    iput-object p2, p0, Lsnr;->f:Lacxs;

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
    check-cast p0, Lsnr;

    .line 12
    .line 13
    invoke-virtual {p0, p1}, Lsnr;->b(Ljava/lang/Object;)Ljava/lang/Object;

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
    iget v1, p0, Lsnr;->d:I

    .line 4
    .line 5
    const/4 v2, 0x1

    .line 6
    if-eqz v1, :cond_1

    .line 7
    .line 8
    iget-object v3, p0, Lsnr;->c:Ljava/lang/Object;

    .line 9
    .line 10
    if-eq v1, v2, :cond_0

    .line 11
    .line 12
    check-cast v3, Lacxs;

    .line 13
    .line 14
    iget-object v0, p0, Lsnr;->b:Ljava/lang/Object;

    .line 15
    .line 16
    check-cast v0, Lsns;

    .line 17
    .line 18
    iget-object p0, p0, Lsnr;->a:Ljava/lang/Object;

    .line 19
    .line 20
    :try_start_0
    invoke-static {p1}, Lacsp;->P(Ljava/lang/Object;)V
    :try_end_0
    .catch Ljava/lang/Exception; {:try_start_0 .. :try_end_0} :catch_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_1

    .line 21
    .line 22
    .line 23
    goto :goto_1

    .line 24
    :cond_0
    check-cast v3, Lsns;

    .line 25
    .line 26
    iget-object v1, p0, Lsnr;->b:Ljava/lang/Object;

    .line 27
    .line 28
    check-cast v1, Lacxs;

    .line 29
    .line 30
    iget-object v2, p0, Lsnr;->a:Ljava/lang/Object;

    .line 31
    .line 32
    invoke-static {p1}, Lacsp;->P(Ljava/lang/Object;)V

    .line 33
    .line 34
    .line 35
    move-object p1, v3

    .line 36
    goto :goto_0

    .line 37
    :cond_1
    invoke-static {p1}, Lacsp;->P(Ljava/lang/Object;)V

    .line 38
    .line 39
    .line 40
    iget-object p1, p0, Lsnr;->e:Lsns;

    .line 41
    .line 42
    iget-object v1, p0, Lsnr;->f:Lacxs;

    .line 43
    .line 44
    iget-object v3, p1, Lsns;->c:Ladno;

    .line 45
    .line 46
    iput-object v3, p0, Lsnr;->a:Ljava/lang/Object;

    .line 47
    .line 48
    iput-object v1, p0, Lsnr;->b:Ljava/lang/Object;

    .line 49
    .line 50
    iput-object p1, p0, Lsnr;->c:Ljava/lang/Object;

    .line 51
    .line 52
    iput v2, p0, Lsnr;->d:I

    .line 53
    .line 54
    invoke-virtual {v3, p0}, Ladno;->b(Lacvx;)Ljava/lang/Object;

    .line 55
    .line 56
    .line 57
    move-result-object v2

    .line 58
    if-eq v2, v0, :cond_2

    .line 59
    .line 60
    move-object v2, v3

    .line 61
    :goto_0
    move-object v3, v1

    .line 62
    :try_start_1
    iget-object v1, p1, Lsns;->a:Ladco;

    .line 63
    .line 64
    iput-object v2, p0, Lsnr;->a:Ljava/lang/Object;

    .line 65
    .line 66
    iput-object p1, p0, Lsnr;->b:Ljava/lang/Object;

    .line 67
    .line 68
    iput-object v3, p0, Lsnr;->c:Ljava/lang/Object;

    .line 69
    .line 70
    const/4 v4, 0x2

    .line 71
    iput v4, p0, Lsnr;->d:I

    .line 72
    .line 73
    invoke-interface {v1, p0}, Ladco;->a(Lacvx;)Ljava/lang/Object;

    .line 74
    .line 75
    .line 76
    move-result-object p0
    :try_end_1
    .catch Ljava/lang/Exception; {:try_start_1 .. :try_end_1} :catch_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 77
    if-eq p0, v0, :cond_2

    .line 78
    .line 79
    move-object v0, p1

    .line 80
    move-object p1, p0

    .line 81
    move-object p0, v2

    .line 82
    :goto_1
    :try_start_2
    invoke-interface {v3, p1}, Lacxs;->a(Ljava/lang/Object;)Ljava/lang/Object;
    :try_end_2
    .catch Ljava/lang/Exception; {:try_start_2 .. :try_end_2} :catch_0
    .catchall {:try_start_2 .. :try_end_2} :catchall_1

    .line 83
    .line 84
    .line 85
    goto :goto_3

    .line 86
    :catch_0
    move-exception p1

    .line 87
    goto :goto_2

    .line 88
    :catchall_0
    move-exception p0

    .line 89
    move-object p1, p0

    .line 90
    move-object p0, v2

    .line 91
    goto :goto_4

    .line 92
    :catch_1
    move-exception p0

    .line 93
    move-object v0, p1

    .line 94
    move-object p1, p0

    .line 95
    move-object p0, v2

    .line 96
    :goto_2
    :try_start_3
    iget-object v0, v0, Lsns;->b:Ljava/util/function/Consumer;

    .line 97
    .line 98
    invoke-static {v0, p1}, La$$ExternalSyntheticApiModelOutline1;->m(Ljava/util/function/Consumer;Ljava/lang/Object;)V
    :try_end_3
    .catchall {:try_start_3 .. :try_end_3} :catchall_1

    .line 99
    .line 100
    .line 101
    :goto_3
    check-cast p0, Ladno;

    .line 102
    .line 103
    invoke-virtual {p0}, Ladno;->d()V

    .line 104
    .line 105
    .line 106
    sget-object v0, Lactx;->a:Lactx;

    .line 107
    .line 108
    goto :goto_5

    .line 109
    :catchall_1
    move-exception p1

    .line 110
    :goto_4
    check-cast p0, Ladno;

    .line 111
    .line 112
    invoke-virtual {p0}, Ladno;->d()V

    .line 113
    .line 114
    .line 115
    throw p1

    .line 116
    :cond_2
    :goto_5
    return-object v0
.end method

.method public final c(Ljava/lang/Object;Lacvx;)Lacvx;
    .locals 1

    .line 1
    new-instance p1, Lsnr;

    .line 2
    .line 3
    iget-object v0, p0, Lsnr;->e:Lsns;

    .line 4
    .line 5
    iget-object p0, p0, Lsnr;->f:Lacxs;

    .line 6
    .line 7
    invoke-direct {p1, v0, p0, p2}, Lsnr;-><init>(Lsns;Lacxs;Lacvx;)V

    .line 8
    .line 9
    .line 10
    return-object p1
.end method
