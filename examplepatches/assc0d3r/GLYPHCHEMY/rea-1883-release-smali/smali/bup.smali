.class public final Lbup;
.super Ljava/lang/Object;
.source "PG"


# instance fields
.field public final a:Ladby;

.field public b:Ljava/util/List;

.field final synthetic c:Lbua;

.field private final d:Ladno;

.field private final e:Lacwc;


# direct methods
.method public constructor <init>(Lbua;Ljava/util/List;Lacwc;)V
    .locals 1

    .line 1
    if-nez p2, :cond_0

    .line 2
    .line 3
    const-string v0, "initTasksList"

    .line 4
    .line 5
    invoke-static {v0}, Lacyo;->i(Ljava/lang/String;)V

    .line 6
    .line 7
    .line 8
    :cond_0
    if-nez p3, :cond_1

    .line 9
    .line 10
    const-string v0, "context"

    .line 11
    .line 12
    invoke-static {v0}, Lacyo;->i(Ljava/lang/String;)V

    .line 13
    .line 14
    .line 15
    :cond_1
    iput-object p1, p0, Lbup;->c:Lbua;

    .line 16
    .line 17
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 18
    .line 19
    .line 20
    new-instance p1, Ladno;

    .line 21
    .line 22
    invoke-direct {p1}, Ladno;-><init>()V

    .line 23
    .line 24
    .line 25
    iput-object p1, p0, Lbup;->d:Ladno;

    .line 26
    .line 27
    new-instance p1, Ladby;

    .line 28
    .line 29
    invoke-direct {p1}, Ladby;-><init>()V

    .line 30
    .line 31
    .line 32
    iput-object p1, p0, Lbup;->a:Ladby;

    .line 33
    .line 34
    iput-object p3, p0, Lbup;->e:Lacwc;

    .line 35
    .line 36
    invoke-static {p2}, Lzws;->bd(Ljava/lang/Iterable;)Ljava/util/List;

    .line 37
    .line 38
    .line 39
    move-result-object p1

    .line 40
    iput-object p1, p0, Lbup;->b:Ljava/util/List;

    .line 41
    .line 42
    return-void
.end method


# virtual methods
.method public final a(Lacvx;)Ljava/lang/Object;
    .locals 5

    .line 1
    instance-of v0, p1, Lbuo;

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    move-object v0, p1

    .line 6
    check-cast v0, Lbuo;

    .line 7
    .line 8
    iget v1, v0, Lbuo;->c:I

    .line 9
    .line 10
    const/high16 v2, -0x80000000

    .line 11
    .line 12
    and-int v3, v1, v2

    .line 13
    .line 14
    if-eqz v3, :cond_0

    .line 15
    .line 16
    sub-int/2addr v1, v2

    .line 17
    iput v1, v0, Lbuo;->c:I

    .line 18
    .line 19
    goto :goto_0

    .line 20
    :cond_0
    new-instance v0, Lbuo;

    .line 21
    .line 22
    invoke-direct {v0, p0, p1}, Lbuo;-><init>(Lbup;Lacvx;)V

    .line 23
    .line 24
    .line 25
    :goto_0
    iget-object p1, v0, Lbuo;->a:Ljava/lang/Object;

    .line 26
    .line 27
    sget-object v1, Lacwf;->a:Lacwf;

    .line 28
    .line 29
    iget v2, v0, Lbuo;->c:I

    .line 30
    .line 31
    const/4 v3, 0x2

    .line 32
    const/4 v4, 0x1

    .line 33
    if-eqz v2, :cond_3

    .line 34
    .line 35
    if-eq v2, v4, :cond_2

    .line 36
    .line 37
    if-ne v2, v3, :cond_1

    .line 38
    .line 39
    iget-object v0, v0, Lbuo;->d:Ladno;

    .line 40
    .line 41
    :try_start_0
    invoke-static {p1}, Lacsp;->P(Ljava/lang/Object;)V
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 42
    .line 43
    .line 44
    goto :goto_2

    .line 45
    :cond_1
    new-instance p0, Ljava/lang/IllegalStateException;

    .line 46
    .line 47
    const-string p1, "call to \'resume\' before \'invoke\' with coroutine"

    .line 48
    .line 49
    invoke-direct {p0, p1}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 50
    .line 51
    .line 52
    throw p0

    .line 53
    :cond_2
    iget-object v2, v0, Lbuo;->d:Ladno;

    .line 54
    .line 55
    invoke-static {p1}, Lacsp;->P(Ljava/lang/Object;)V

    .line 56
    .line 57
    .line 58
    move-object p1, v2

    .line 59
    goto :goto_1

    .line 60
    :cond_3
    invoke-static {p1}, Lacsp;->P(Ljava/lang/Object;)V

    .line 61
    .line 62
    .line 63
    iget-object p1, p0, Lbup;->a:Ladby;

    .line 64
    .line 65
    invoke-virtual {p1}, Ladef;->w()Z

    .line 66
    .line 67
    .line 68
    move-result p1

    .line 69
    if-eqz p1, :cond_4

    .line 70
    .line 71
    sget-object v1, Lactx;->a:Lactx;

    .line 72
    .line 73
    goto :goto_4

    .line 74
    :cond_4
    iget-object p1, p0, Lbup;->d:Ladno;

    .line 75
    .line 76
    iput-object p1, v0, Lbuo;->d:Ladno;

    .line 77
    .line 78
    iput v4, v0, Lbuo;->c:I

    .line 79
    .line 80
    invoke-virtual {p1, v0}, Ladno;->b(Lacvx;)Ljava/lang/Object;

    .line 81
    .line 82
    .line 83
    move-result-object v2

    .line 84
    if-eq v2, v1, :cond_6

    .line 85
    .line 86
    :goto_1
    :try_start_1
    iget-object v2, p0, Lbup;->a:Ladby;

    .line 87
    .line 88
    invoke-virtual {v2}, Ladef;->w()Z

    .line 89
    .line 90
    .line 91
    move-result v2

    .line 92
    if-eqz v2, :cond_5

    .line 93
    .line 94
    sget-object v1, Lactx;->a:Lactx;
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_1

    .line 95
    .line 96
    invoke-virtual {p1}, Ladno;->d()V

    .line 97
    .line 98
    .line 99
    goto :goto_4

    .line 100
    :cond_5
    :try_start_2
    iput-object p1, v0, Lbuo;->d:Ladno;

    .line 101
    .line 102
    iput v3, v0, Lbuo;->c:I

    .line 103
    .line 104
    invoke-virtual {p0, v0}, Lbup;->b(Lacvx;)Ljava/lang/Object;

    .line 105
    .line 106
    .line 107
    move-result-object v0
    :try_end_2
    .catchall {:try_start_2 .. :try_end_2} :catchall_1

    .line 108
    if-eq v0, v1, :cond_6

    .line 109
    .line 110
    move-object v0, p1

    .line 111
    :goto_2
    :try_start_3
    iget-object p0, p0, Lbup;->a:Ladby;

    .line 112
    .line 113
    sget-object p1, Lactx;->a:Lactx;

    .line 114
    .line 115
    invoke-virtual {p0, p1}, Ladef;->S(Ljava/lang/Object;)Z
    :try_end_3
    .catchall {:try_start_3 .. :try_end_3} :catchall_0

    .line 116
    .line 117
    .line 118
    invoke-virtual {v0}, Ladno;->d()V

    .line 119
    .line 120
    .line 121
    sget-object v1, Lactx;->a:Lactx;

    .line 122
    .line 123
    goto :goto_4

    .line 124
    :catchall_0
    move-exception p0

    .line 125
    goto :goto_3

    .line 126
    :catchall_1
    move-exception p0

    .line 127
    move-object v0, p1

    .line 128
    :goto_3
    invoke-virtual {v0}, Ladno;->d()V

    .line 129
    .line 130
    .line 131
    throw p0

    .line 132
    :cond_6
    :goto_4
    return-object v1
.end method

.method protected final b(Lacvx;)Ljava/lang/Object;
    .locals 10

    .line 1
    instance-of v0, p1, Lbso;

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    move-object v0, p1

    .line 6
    check-cast v0, Lbso;

    .line 7
    .line 8
    iget v1, v0, Lbso;->b:I

    .line 9
    .line 10
    const/high16 v2, -0x80000000

    .line 11
    .line 12
    and-int v3, v1, v2

    .line 13
    .line 14
    if-eqz v3, :cond_0

    .line 15
    .line 16
    sub-int/2addr v1, v2

    .line 17
    iput v1, v0, Lbso;->b:I

    .line 18
    .line 19
    goto :goto_0

    .line 20
    :cond_0
    new-instance v0, Lbso;

    .line 21
    .line 22
    invoke-direct {v0, p0, p1}, Lbso;-><init>(Lbup;Lacvx;)V

    .line 23
    .line 24
    .line 25
    :goto_0
    iget-object p1, v0, Lbso;->a:Ljava/lang/Object;

    .line 26
    .line 27
    sget-object v1, Lacwf;->a:Lacwf;

    .line 28
    .line 29
    iget v2, v0, Lbso;->b:I

    .line 30
    .line 31
    const/4 v3, 0x2

    .line 32
    const/4 v4, 0x1

    .line 33
    if-eqz v2, :cond_3

    .line 34
    .line 35
    if-eq v2, v4, :cond_2

    .line 36
    .line 37
    if-ne v2, v3, :cond_1

    .line 38
    .line 39
    invoke-static {p1}, Lacsp;->P(Ljava/lang/Object;)V

    .line 40
    .line 41
    .line 42
    goto :goto_2

    .line 43
    :cond_1
    new-instance p0, Ljava/lang/IllegalStateException;

    .line 44
    .line 45
    const-string p1, "call to \'resume\' before \'invoke\' with coroutine"

    .line 46
    .line 47
    invoke-direct {p0, p1}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 48
    .line 49
    .line 50
    throw p0

    .line 51
    :cond_2
    invoke-static {p1}, Lacsp;->P(Ljava/lang/Object;)V

    .line 52
    .line 53
    .line 54
    goto :goto_1

    .line 55
    :cond_3
    invoke-static {p1}, Lacsp;->P(Ljava/lang/Object;)V

    .line 56
    .line 57
    .line 58
    iput v4, v0, Lbso;->b:I

    .line 59
    .line 60
    const/4 p1, 0x0

    .line 61
    :goto_1
    iget-object v2, p0, Lbup;->e:Lacwc;

    .line 62
    .line 63
    iget-object v5, p0, Lbup;->c:Lbua;

    .line 64
    .line 65
    move-object v6, p1

    .line 66
    check-cast v6, Lair;

    .line 67
    .line 68
    new-instance v4, Lbta;

    .line 69
    .line 70
    const/4 v8, 0x0

    .line 71
    const/4 v9, 0x1

    .line 72
    move-object v7, p0

    .line 73
    invoke-direct/range {v4 .. v9}, Lbta;-><init>(Lbua;Lair;Lbup;Lacvx;I)V

    .line 74
    .line 75
    .line 76
    iput v3, v0, Lbso;->b:I

    .line 77
    .line 78
    invoke-static {v2, v4, v0}, Lacyz;->j(Lacwc;Lacxw;Lacvx;)Ljava/lang/Object;

    .line 79
    .line 80
    .line 81
    move-result-object p0

    .line 82
    if-eq p0, v1, :cond_4

    .line 83
    .line 84
    :goto_2
    sget-object v1, Lactx;->a:Lactx;

    .line 85
    .line 86
    :cond_4
    return-object v1
.end method
