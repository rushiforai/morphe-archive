.class public final Lnyu;
.super Lacws;
.source "PG"

# interfaces
.implements Lacxx;


# instance fields
.field a:I

.field synthetic b:Ljava/lang/Object;

.field final synthetic c:Lacxw;

.field private synthetic d:Ljava/lang/Object;


# direct methods
.method public constructor <init>(Lacxw;Lacvx;)V
    .locals 0

    .line 1
    iput-object p1, p0, Lnyu;->c:Lacxw;

    .line 2
    .line 3
    const/4 p1, 0x3

    .line 4
    invoke-direct {p0, p1, p2}, Lacws;-><init>(ILacvx;)V

    .line 5
    .line 6
    .line 7
    return-void
.end method


# virtual methods
.method public final bridge synthetic a(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    .locals 1

    .line 1
    check-cast p1, Ladhe;

    .line 2
    .line 3
    check-cast p3, Lacvx;

    .line 4
    .line 5
    new-instance v0, Lnyu;

    .line 6
    .line 7
    iget-object p0, p0, Lnyu;->c:Lacxw;

    .line 8
    .line 9
    invoke-direct {v0, p0, p3}, Lnyu;-><init>(Lacxw;Lacvx;)V

    .line 10
    .line 11
    .line 12
    iput-object p1, v0, Lnyu;->d:Ljava/lang/Object;

    .line 13
    .line 14
    iput-object p2, v0, Lnyu;->b:Ljava/lang/Object;

    .line 15
    .line 16
    sget-object p0, Lactx;->a:Lactx;

    .line 17
    .line 18
    invoke-virtual {v0, p0}, Lnyu;->b(Ljava/lang/Object;)Ljava/lang/Object;

    .line 19
    .line 20
    .line 21
    move-result-object p0

    .line 22
    return-object p0
.end method

.method public final b(Ljava/lang/Object;)Ljava/lang/Object;
    .locals 8

    .line 1
    sget-object v0, Lacwf;->a:Lacwf;

    .line 2
    .line 3
    iget v1, p0, Lnyu;->a:I

    .line 4
    .line 5
    const/4 v2, 0x3

    .line 6
    const/4 v3, 0x2

    .line 7
    const/4 v4, 0x1

    .line 8
    const/4 v5, 0x0

    .line 9
    if-eqz v1, :cond_3

    .line 10
    .line 11
    if-eq v1, v4, :cond_2

    .line 12
    .line 13
    if-eq v1, v3, :cond_1

    .line 14
    .line 15
    if-eq v1, v2, :cond_0

    .line 16
    .line 17
    invoke-static {p1}, Lacsp;->P(Ljava/lang/Object;)V

    .line 18
    .line 19
    .line 20
    goto :goto_2

    .line 21
    :cond_0
    iget-object v1, p0, Lnyu;->d:Ljava/lang/Object;

    .line 22
    .line 23
    :try_start_0
    invoke-static {p1}, Lacsp;->P(Ljava/lang/Object;)V
    :try_end_0
    .catch Ljava/util/concurrent/CancellationException; {:try_start_0 .. :try_end_0} :catch_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 24
    .line 25
    .line 26
    goto :goto_2

    .line 27
    :cond_1
    iget-object v1, p0, Lnyu;->d:Ljava/lang/Object;

    .line 28
    .line 29
    :try_start_1
    invoke-static {p1}, Lacsp;->P(Ljava/lang/Object;)V
    :try_end_1
    .catch Ljava/util/concurrent/CancellationException; {:try_start_1 .. :try_end_1} :catch_0
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 30
    .line 31
    .line 32
    goto :goto_1

    .line 33
    :cond_2
    iget-object v1, p0, Lnyu;->b:Ljava/lang/Object;

    .line 34
    .line 35
    iget-object v4, p0, Lnyu;->d:Ljava/lang/Object;

    .line 36
    .line 37
    invoke-static {p1}, Lacsp;->P(Ljava/lang/Object;)V

    .line 38
    .line 39
    .line 40
    move-object p1, v1

    .line 41
    move-object v1, v4

    .line 42
    goto :goto_0

    .line 43
    :cond_3
    invoke-static {p1}, Lacsp;->P(Ljava/lang/Object;)V

    .line 44
    .line 45
    .line 46
    iget-object p1, p0, Lnyu;->d:Ljava/lang/Object;

    .line 47
    .line 48
    iget-object v1, p0, Lnyu;->b:Ljava/lang/Object;

    .line 49
    .line 50
    new-instance v6, Lnys;

    .line 51
    .line 52
    invoke-direct {v6}, Lnys;-><init>()V

    .line 53
    .line 54
    .line 55
    iput v4, p0, Lnyu;->a:I

    .line 56
    .line 57
    invoke-interface {p1, v6, p0}, Ladhe;->a(Ljava/lang/Object;Lacvx;)Ljava/lang/Object;

    .line 58
    .line 59
    .line 60
    move-result-object v4

    .line 61
    if-eq v4, v0, :cond_5

    .line 62
    .line 63
    move-object v7, v1

    .line 64
    move-object v1, p1

    .line 65
    move-object p1, v7

    .line 66
    :goto_0
    :try_start_2
    iget-object v4, p0, Lnyu;->c:Lacxw;

    .line 67
    .line 68
    iput-object v1, p0, Lnyu;->d:Ljava/lang/Object;

    .line 69
    .line 70
    iput-object v5, p0, Lnyu;->b:Ljava/lang/Object;

    .line 71
    .line 72
    iput v3, p0, Lnyu;->a:I

    .line 73
    .line 74
    invoke-interface {v4, p1, p0}, Lacxw;->a(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 75
    .line 76
    .line 77
    move-result-object p1

    .line 78
    if-eq p1, v0, :cond_5

    .line 79
    .line 80
    :goto_1
    new-instance v3, Lnyt;

    .line 81
    .line 82
    invoke-direct {v3, p1}, Lnyt;-><init>(Ljava/lang/Object;)V

    .line 83
    .line 84
    .line 85
    iput-object v1, p0, Lnyu;->d:Ljava/lang/Object;

    .line 86
    .line 87
    iput v2, p0, Lnyu;->a:I

    .line 88
    .line 89
    invoke-interface {v1, v3, p0}, Ladhe;->a(Ljava/lang/Object;Lacvx;)Ljava/lang/Object;

    .line 90
    .line 91
    .line 92
    move-result-object p0
    :try_end_2
    .catch Ljava/util/concurrent/CancellationException; {:try_start_2 .. :try_end_2} :catch_0
    .catchall {:try_start_2 .. :try_end_2} :catchall_0

    .line 93
    if-ne p0, v0, :cond_4

    .line 94
    .line 95
    goto :goto_3

    .line 96
    :catchall_0
    move-exception p1

    .line 97
    new-instance v2, Lnyq;

    .line 98
    .line 99
    invoke-direct {v2, p1}, Lnyq;-><init>(Ljava/lang/Throwable;)V

    .line 100
    .line 101
    .line 102
    iput-object v5, p0, Lnyu;->d:Ljava/lang/Object;

    .line 103
    .line 104
    iput-object v5, p0, Lnyu;->b:Ljava/lang/Object;

    .line 105
    .line 106
    const/4 p1, 0x4

    .line 107
    iput p1, p0, Lnyu;->a:I

    .line 108
    .line 109
    invoke-interface {v1, v2, p0}, Ladhe;->a(Ljava/lang/Object;Lacvx;)Ljava/lang/Object;

    .line 110
    .line 111
    .line 112
    move-result-object p0

    .line 113
    if-eq p0, v0, :cond_5

    .line 114
    .line 115
    :cond_4
    :goto_2
    sget-object v0, Lactx;->a:Lactx;

    .line 116
    .line 117
    goto :goto_3

    .line 118
    :catch_0
    move-exception p0

    .line 119
    throw p0

    .line 120
    :cond_5
    :goto_3
    return-object v0
.end method
