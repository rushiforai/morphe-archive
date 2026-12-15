.class public final Lbua;
.super Ljava/lang/Object;
.source "PG"


# instance fields
.field public final a:Lbuu;

.field public final b:Lbsh;

.field public final c:Ladci;

.field public final d:Ladhd;

.field public final e:Lacth;

.field public final f:Lacth;

.field public final g:Lbup;

.field public final h:Lbwv;

.field public final i:Llhc;

.field private j:I

.field private k:Ladds;

.field private final l:Ladno;


# direct methods
.method public constructor <init>(Lbuu;Ljava/util/List;Lbsh;Lacwc;)V
    .locals 3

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
    const-string v0, "corruptionHandler"

    .line 11
    .line 12
    invoke-static {v0}, Lacyo;->i(Ljava/lang/String;)V

    .line 13
    .line 14
    .line 15
    :cond_1
    if-nez p4, :cond_2

    .line 16
    .line 17
    const-string v0, "context"

    .line 18
    .line 19
    invoke-static {v0}, Lacyo;->i(Ljava/lang/String;)V

    .line 20
    .line 21
    .line 22
    :cond_2
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 23
    .line 24
    .line 25
    iput-object p1, p0, Lbua;->a:Lbuu;

    .line 26
    .line 27
    iput-object p3, p0, Lbua;->b:Lbsh;

    .line 28
    .line 29
    sget-object p1, Ladds;->d:Lcin;

    .line 30
    .line 31
    invoke-interface {p4, p1}, Lacwc;->get(Lacwb;)Lacwa;

    .line 32
    .line 33
    .line 34
    move-result-object p1

    .line 35
    check-cast p1, Ladds;

    .line 36
    .line 37
    if-eqz p1, :cond_3

    .line 38
    .line 39
    invoke-interface {p4, p1}, Lacwc;->plus(Lacwc;)Lacwc;

    .line 40
    .line 41
    .line 42
    move-result-object p1

    .line 43
    invoke-static {p1}, Ladcl;->g(Lacwc;)Ladci;

    .line 44
    .line 45
    .line 46
    move-result-object p1

    .line 47
    iput-object p1, p0, Lbua;->c:Ladci;

    .line 48
    .line 49
    new-instance p3, Lcjc;

    .line 50
    .line 51
    const/4 p4, 0x0

    .line 52
    const/4 v0, 0x1

    .line 53
    invoke-direct {p3, p0, p4, v0}, Lcjc;-><init>(Lbua;Lacvx;I)V

    .line 54
    .line 55
    .line 56
    new-instance v1, Ladgv;

    .line 57
    .line 58
    invoke-direct {v1, p3}, Ladgv;-><init>(Lacxw;)V

    .line 59
    .line 60
    .line 61
    iput-object v1, p0, Lbua;->d:Ladhd;

    .line 62
    .line 63
    new-instance p3, Ladno;

    .line 64
    .line 65
    invoke-direct {p3}, Ladno;-><init>()V

    .line 66
    .line 67
    .line 68
    iput-object p3, p0, Lbua;->l:Ladno;

    .line 69
    .line 70
    new-instance p3, Llhc;

    .line 71
    .line 72
    invoke-direct {p3, p4, p4, p4}, Llhc;-><init>([B[B[B)V

    .line 73
    .line 74
    .line 75
    iput-object p3, p0, Lbua;->i:Llhc;

    .line 76
    .line 77
    new-instance p3, Lbup;

    .line 78
    .line 79
    move-object v1, p1

    .line 80
    check-cast v1, Ladlb;

    .line 81
    .line 82
    iget-object v1, v1, Ladlb;->a:Lacwc;

    .line 83
    .line 84
    invoke-direct {p3, p0, p2, v1}, Lbup;-><init>(Lbua;Ljava/util/List;Lacwc;)V

    .line 85
    .line 86
    .line 87
    iput-object p3, p0, Lbua;->g:Lbup;

    .line 88
    .line 89
    new-instance p2, Lmm;

    .line 90
    .line 91
    const/4 p3, 0x2

    .line 92
    invoke-direct {p2, p0, p3}, Lmm;-><init>(Ljava/lang/Object;I)V

    .line 93
    .line 94
    .line 95
    new-instance p3, Lacto;

    .line 96
    .line 97
    invoke-direct {p3, p2}, Lacto;-><init>(Lacxh;)V

    .line 98
    .line 99
    .line 100
    iput-object p3, p0, Lbua;->e:Lacth;

    .line 101
    .line 102
    new-instance p2, Lmm;

    .line 103
    .line 104
    const/4 p3, 0x3

    .line 105
    invoke-direct {p2, p0, p3}, Lmm;-><init>(Ljava/lang/Object;I)V

    .line 106
    .line 107
    .line 108
    new-instance p3, Lacto;

    .line 109
    .line 110
    invoke-direct {p3, p2}, Lacto;-><init>(Lacxh;)V

    .line 111
    .line 112
    .line 113
    iput-object p3, p0, Lbua;->f:Lacth;

    .line 114
    .line 115
    new-instance p2, Lbwv;

    .line 116
    .line 117
    new-instance p3, Lckv;

    .line 118
    .line 119
    invoke-direct {p3, p0, v0}, Lckv;-><init>(Ljava/lang/Object;I)V

    .line 120
    .line 121
    .line 122
    new-instance v1, Lacvz;

    .line 123
    .line 124
    invoke-direct {v1, v0}, Lacvz;-><init>(I)V

    .line 125
    .line 126
    .line 127
    new-instance v2, Lcix;

    .line 128
    .line 129
    invoke-direct {v2, p0, p4, v0}, Lcix;-><init>(Lbua;Lacvx;I)V

    .line 130
    .line 131
    .line 132
    invoke-direct {p2, p1, p3, v1, v2}, Lbwv;-><init>(Ladci;Lacxs;Lacxw;Lacxw;)V

    .line 133
    .line 134
    .line 135
    iput-object p2, p0, Lbua;->h:Lbwv;

    .line 136
    .line 137
    return-void

    .line 138
    :cond_3
    invoke-static {p4}, Ljava/util/Objects;->toString(Ljava/lang/Object;)Ljava/lang/String;

    .line 139
    .line 140
    .line 141
    invoke-static {p4}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 142
    .line 143
    .line 144
    move-result-object p0

    .line 145
    new-instance p1, Ljava/lang/IllegalStateException;

    .line 146
    .line 147
    const-string p2, "Missing Job on Coroutine context: "

    .line 148
    .line 149
    invoke-virtual {p2, p0}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 150
    .line 151
    .line 152
    move-result-object p0

    .line 153
    invoke-direct {p1, p0}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 154
    .line 155
    .line 156
    throw p1
.end method


# virtual methods
.method public final a(Lacvx;)Ljava/lang/Object;
    .locals 5

    .line 1
    instance-of v0, p1, Lbss;

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    move-object v0, p1

    .line 6
    check-cast v0, Lbss;

    .line 7
    .line 8
    iget v1, v0, Lbss;->c:I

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
    iput v1, v0, Lbss;->c:I

    .line 18
    .line 19
    goto :goto_0

    .line 20
    :cond_0
    new-instance v0, Lbss;

    .line 21
    .line 22
    invoke-direct {v0, p0, p1}, Lbss;-><init>(Lbua;Lacvx;)V

    .line 23
    .line 24
    .line 25
    :goto_0
    iget-object p1, v0, Lbss;->a:Ljava/lang/Object;

    .line 26
    .line 27
    sget-object v1, Lacwf;->a:Lacwf;

    .line 28
    .line 29
    iget v2, v0, Lbss;->c:I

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
    iget-object p1, p0, Lbua;->c:Ladci;

    .line 59
    .line 60
    check-cast p1, Ladlb;

    .line 61
    .line 62
    iget-object p1, p1, Ladlb;->a:Lacwc;

    .line 63
    .line 64
    invoke-static {p1}, Lacyz;->D(Lacwc;)V

    .line 65
    .line 66
    .line 67
    iput v4, v0, Lbss;->c:I

    .line 68
    .line 69
    const/4 p1, 0x0

    .line 70
    :goto_1
    check-cast p1, Lair;

    .line 71
    .line 72
    iput v3, v0, Lbss;->c:I

    .line 73
    .line 74
    invoke-virtual {p0, v0}, Lbua;->k(Lacvx;)Ljava/lang/Object;

    .line 75
    .line 76
    .line 77
    move-result-object p1

    .line 78
    if-eq p1, v1, :cond_9

    .line 79
    .line 80
    :goto_2
    check-cast p1, Lbut;

    .line 81
    .line 82
    instance-of p0, p1, Lbsi;

    .line 83
    .line 84
    if-eqz p0, :cond_4

    .line 85
    .line 86
    check-cast p1, Lbsi;

    .line 87
    .line 88
    iget-object v1, p1, Lbsi;->a:Ljava/lang/Object;

    .line 89
    .line 90
    goto :goto_3

    .line 91
    :cond_4
    instance-of p0, p1, Lbuw;

    .line 92
    .line 93
    const-string v0, "This is a bug in DataStore. Please file a bug at: https://issuetracker.google.com/issues/new?component=907884&template=1466542"

    .line 94
    .line 95
    if-nez p0, :cond_8

    .line 96
    .line 97
    instance-of p0, p1, Lbun;

    .line 98
    .line 99
    if-nez p0, :cond_7

    .line 100
    .line 101
    instance-of p0, p1, Lbul;

    .line 102
    .line 103
    if-nez p0, :cond_6

    .line 104
    .line 105
    instance-of p0, p1, Lbum;

    .line 106
    .line 107
    if-eqz p0, :cond_5

    .line 108
    .line 109
    new-instance p0, Ljava/lang/IllegalStateException;

    .line 110
    .line 111
    invoke-direct {p0, v0}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 112
    .line 113
    .line 114
    throw p0

    .line 115
    :cond_5
    new-instance p0, Lacti;

    .line 116
    .line 117
    invoke-direct {p0}, Lacti;-><init>()V

    .line 118
    .line 119
    .line 120
    throw p0

    .line 121
    :cond_6
    check-cast p1, Lbul;

    .line 122
    .line 123
    iget-object p0, p1, Lbul;->a:Ljava/lang/Throwable;

    .line 124
    .line 125
    throw p0

    .line 126
    :cond_7
    check-cast p1, Lbun;

    .line 127
    .line 128
    iget-object p0, p1, Lbun;->a:Ljava/lang/Throwable;

    .line 129
    .line 130
    throw p0

    .line 131
    :cond_8
    new-instance p0, Ljava/lang/IllegalStateException;

    .line 132
    .line 133
    invoke-direct {p0, v0}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 134
    .line 135
    .line 136
    throw p0

    .line 137
    :cond_9
    :goto_3
    return-object v1
.end method

.method public final b(Lacvx;)Ljava/lang/Object;
    .locals 4

    .line 1
    instance-of v0, p1, Lbsy;

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    move-object v0, p1

    .line 6
    check-cast v0, Lbsy;

    .line 7
    .line 8
    iget v1, v0, Lbsy;->c:I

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
    iput v1, v0, Lbsy;->c:I

    .line 18
    .line 19
    goto :goto_0

    .line 20
    :cond_0
    new-instance v0, Lbsy;

    .line 21
    .line 22
    invoke-direct {v0, p0, p1}, Lbsy;-><init>(Lbua;Lacvx;)V

    .line 23
    .line 24
    .line 25
    :goto_0
    iget-object p1, v0, Lbsy;->a:Ljava/lang/Object;

    .line 26
    .line 27
    sget-object v1, Lacwf;->a:Lacwf;

    .line 28
    .line 29
    iget v2, v0, Lbsy;->c:I

    .line 30
    .line 31
    const/4 v3, 0x1

    .line 32
    if-eqz v2, :cond_2

    .line 33
    .line 34
    if-ne v2, v3, :cond_1

    .line 35
    .line 36
    iget-object v0, v0, Lbsy;->d:Ladno;

    .line 37
    .line 38
    invoke-static {p1}, Lacsp;->P(Ljava/lang/Object;)V

    .line 39
    .line 40
    .line 41
    goto :goto_1

    .line 42
    :cond_1
    new-instance p0, Ljava/lang/IllegalStateException;

    .line 43
    .line 44
    const-string p1, "call to \'resume\' before \'invoke\' with coroutine"

    .line 45
    .line 46
    invoke-direct {p0, p1}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 47
    .line 48
    .line 49
    throw p0

    .line 50
    :cond_2
    invoke-static {p1}, Lacsp;->P(Ljava/lang/Object;)V

    .line 51
    .line 52
    .line 53
    iget-object p1, p0, Lbua;->l:Ladno;

    .line 54
    .line 55
    iput-object p1, v0, Lbsy;->d:Ladno;

    .line 56
    .line 57
    iput v3, v0, Lbsy;->c:I

    .line 58
    .line 59
    invoke-virtual {p1, v0}, Ladno;->b(Lacvx;)Ljava/lang/Object;

    .line 60
    .line 61
    .line 62
    move-result-object v0

    .line 63
    if-eq v0, v1, :cond_5

    .line 64
    .line 65
    move-object v0, p1

    .line 66
    :goto_1
    :try_start_0
    iget p1, p0, Lbua;->j:I

    .line 67
    .line 68
    add-int/lit8 p1, p1, -0x1

    .line 69
    .line 70
    iput p1, p0, Lbua;->j:I

    .line 71
    .line 72
    if-nez p1, :cond_4

    .line 73
    .line 74
    iget-object p1, p0, Lbua;->k:Ladds;

    .line 75
    .line 76
    const/4 v1, 0x0

    .line 77
    if-eqz p1, :cond_3

    .line 78
    .line 79
    invoke-interface {p1, v1}, Ladds;->t(Ljava/util/concurrent/CancellationException;)V

    .line 80
    .line 81
    .line 82
    :cond_3
    iput-object v1, p0, Lbua;->k:Ladds;
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 83
    .line 84
    :cond_4
    invoke-virtual {v0}, Ladno;->d()V

    .line 85
    .line 86
    .line 87
    sget-object v1, Lactx;->a:Lactx;

    .line 88
    .line 89
    goto :goto_2

    .line 90
    :catchall_0
    move-exception p0

    .line 91
    invoke-virtual {v0}, Ladno;->d()V

    .line 92
    .line 93
    .line 94
    throw p0

    .line 95
    :cond_5
    :goto_2
    return-object v1
.end method

.method public final c(Lacvx;)Ljava/lang/Object;
    .locals 5

    .line 1
    instance-of v0, p1, Lbtc;

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    move-object v0, p1

    .line 6
    check-cast v0, Lbtc;

    .line 7
    .line 8
    iget v1, v0, Lbtc;->c:I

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
    iput v1, v0, Lbtc;->c:I

    .line 18
    .line 19
    goto :goto_0

    .line 20
    :cond_0
    new-instance v0, Lbtc;

    .line 21
    .line 22
    invoke-direct {v0, p0, p1}, Lbtc;-><init>(Lbua;Lacvx;)V

    .line 23
    .line 24
    .line 25
    :goto_0
    iget-object p1, v0, Lbtc;->a:Ljava/lang/Object;

    .line 26
    .line 27
    sget-object v1, Lacwf;->a:Lacwf;

    .line 28
    .line 29
    iget v2, v0, Lbtc;->c:I

    .line 30
    .line 31
    const/4 v3, 0x1

    .line 32
    if-eqz v2, :cond_2

    .line 33
    .line 34
    if-ne v2, v3, :cond_1

    .line 35
    .line 36
    iget-object v0, v0, Lbtc;->d:Ladno;

    .line 37
    .line 38
    invoke-static {p1}, Lacsp;->P(Ljava/lang/Object;)V

    .line 39
    .line 40
    .line 41
    goto :goto_1

    .line 42
    :cond_1
    new-instance p0, Ljava/lang/IllegalStateException;

    .line 43
    .line 44
    const-string p1, "call to \'resume\' before \'invoke\' with coroutine"

    .line 45
    .line 46
    invoke-direct {p0, p1}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 47
    .line 48
    .line 49
    throw p0

    .line 50
    :cond_2
    invoke-static {p1}, Lacsp;->P(Ljava/lang/Object;)V

    .line 51
    .line 52
    .line 53
    iget-object p1, p0, Lbua;->l:Ladno;

    .line 54
    .line 55
    iput-object p1, v0, Lbtc;->d:Ladno;

    .line 56
    .line 57
    iput v3, v0, Lbtc;->c:I

    .line 58
    .line 59
    invoke-virtual {p1, v0}, Ladno;->b(Lacvx;)Ljava/lang/Object;

    .line 60
    .line 61
    .line 62
    move-result-object v0

    .line 63
    if-eq v0, v1, :cond_4

    .line 64
    .line 65
    move-object v0, p1

    .line 66
    :goto_1
    :try_start_0
    iget p1, p0, Lbua;->j:I

    .line 67
    .line 68
    add-int/2addr p1, v3

    .line 69
    iput p1, p0, Lbua;->j:I

    .line 70
    .line 71
    if-ne p1, v3, :cond_3

    .line 72
    .line 73
    iget-object p1, p0, Lbua;->c:Ladci;

    .line 74
    .line 75
    new-instance v1, Laha;

    .line 76
    .line 77
    const/16 v2, 0x9

    .line 78
    .line 79
    const/4 v3, 0x0

    .line 80
    invoke-direct {v1, p0, v3, v2, v3}, Laha;-><init>(Lbua;Lacvx;I[B)V

    .line 81
    .line 82
    .line 83
    const/4 v2, 0x0

    .line 84
    const/4 v4, 0x3

    .line 85
    invoke-static {p1, v3, v2, v1, v4}, Lacyz;->n(Ladci;Lacwc;ILacxw;I)Ladds;

    .line 86
    .line 87
    .line 88
    move-result-object p1

    .line 89
    iput-object p1, p0, Lbua;->k:Ladds;
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 90
    .line 91
    :cond_3
    invoke-virtual {v0}, Ladno;->d()V

    .line 92
    .line 93
    .line 94
    sget-object v1, Lactx;->a:Lactx;

    .line 95
    .line 96
    goto :goto_2

    .line 97
    :catchall_0
    move-exception p0

    .line 98
    invoke-virtual {v0}, Ladno;->d()V

    .line 99
    .line 100
    .line 101
    throw p0

    .line 102
    :cond_4
    :goto_2
    return-object v1
.end method

.method public final d(ZLacvx;)Ljava/lang/Object;
    .locals 8

    .line 1
    instance-of v0, p2, Lbtg;

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    move-object v0, p2

    .line 6
    check-cast v0, Lbtg;

    .line 7
    .line 8
    iget v1, v0, Lbtg;->h:I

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
    iput v1, v0, Lbtg;->h:I

    .line 18
    .line 19
    goto :goto_0

    .line 20
    :cond_0
    new-instance v0, Lbtg;

    .line 21
    .line 22
    invoke-direct {v0, p0, p2}, Lbtg;-><init>(Lbua;Lacvx;)V

    .line 23
    .line 24
    .line 25
    :goto_0
    iget-object p2, v0, Lbtg;->f:Ljava/lang/Object;

    .line 26
    .line 27
    sget-object v1, Lacwf;->a:Lacwf;

    .line 28
    .line 29
    iget v2, v0, Lbtg;->h:I

    .line 30
    .line 31
    const/4 v3, 0x3

    .line 32
    const/4 v4, 0x2

    .line 33
    const/4 v5, 0x1

    .line 34
    if-eqz v2, :cond_4

    .line 35
    .line 36
    if-eq v2, v5, :cond_3

    .line 37
    .line 38
    if-eq v2, v4, :cond_2

    .line 39
    .line 40
    if-ne v2, v3, :cond_1

    .line 41
    .line 42
    iget p1, v0, Lbtg;->e:I

    .line 43
    .line 44
    iget p1, v0, Lbtg;->d:I

    .line 45
    .line 46
    iget-boolean p1, v0, Lbtg;->a:Z

    .line 47
    .line 48
    iget-object p1, v0, Lbtg;->c:Ljava/lang/Object;

    .line 49
    .line 50
    iget-object p1, v0, Lbtg;->b:Ljava/lang/Object;

    .line 51
    .line 52
    invoke-static {p2}, Lacsp;->P(Ljava/lang/Object;)V

    .line 53
    .line 54
    .line 55
    goto/16 :goto_4

    .line 56
    .line 57
    :cond_1
    new-instance p0, Ljava/lang/IllegalStateException;

    .line 58
    .line 59
    const-string p1, "call to \'resume\' before \'invoke\' with coroutine"

    .line 60
    .line 61
    invoke-direct {p0, p1}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 62
    .line 63
    .line 64
    throw p0

    .line 65
    :cond_2
    iget p1, v0, Lbtg;->e:I

    .line 66
    .line 67
    iget p1, v0, Lbtg;->d:I

    .line 68
    .line 69
    iget-boolean p1, v0, Lbtg;->a:Z

    .line 70
    .line 71
    iget-object p1, v0, Lbtg;->c:Ljava/lang/Object;

    .line 72
    .line 73
    iget-object p1, v0, Lbtg;->b:Ljava/lang/Object;

    .line 74
    .line 75
    invoke-static {p2}, Lacsp;->P(Ljava/lang/Object;)V

    .line 76
    .line 77
    .line 78
    goto :goto_3

    .line 79
    :cond_3
    iget-boolean p1, v0, Lbtg;->a:Z

    .line 80
    .line 81
    iget-object v2, v0, Lbtg;->b:Ljava/lang/Object;

    .line 82
    .line 83
    invoke-static {p2}, Lacsp;->P(Ljava/lang/Object;)V

    .line 84
    .line 85
    .line 86
    goto :goto_1

    .line 87
    :cond_4
    invoke-static {p2}, Lacsp;->P(Ljava/lang/Object;)V

    .line 88
    .line 89
    .line 90
    iget-object p2, p0, Lbua;->i:Llhc;

    .line 91
    .line 92
    invoke-virtual {p2}, Llhc;->v()Lbut;

    .line 93
    .line 94
    .line 95
    move-result-object v2

    .line 96
    instance-of p2, v2, Lbuw;

    .line 97
    .line 98
    if-nez p2, :cond_9

    .line 99
    .line 100
    invoke-virtual {p0}, Lbua;->m()Lluk;

    .line 101
    .line 102
    .line 103
    move-result-object p2

    .line 104
    iput-object v2, v0, Lbtg;->b:Ljava/lang/Object;

    .line 105
    .line 106
    iput-boolean p1, v0, Lbtg;->a:Z

    .line 107
    .line 108
    iput v5, v0, Lbtg;->h:I

    .line 109
    .line 110
    invoke-virtual {p2}, Lluk;->l()Ljava/lang/Object;

    .line 111
    .line 112
    .line 113
    move-result-object p2

    .line 114
    if-eq p2, v1, :cond_8

    .line 115
    .line 116
    :goto_1
    check-cast p2, Ljava/lang/Number;

    .line 117
    .line 118
    invoke-virtual {p2}, Ljava/lang/Number;->intValue()I

    .line 119
    .line 120
    .line 121
    move-result p2

    .line 122
    instance-of v6, v2, Lbsi;

    .line 123
    .line 124
    if-eqz v6, :cond_5

    .line 125
    .line 126
    move-object v7, v2

    .line 127
    check-cast v7, Lbsi;

    .line 128
    .line 129
    iget v7, v7, Lbut;->c:I

    .line 130
    .line 131
    goto :goto_2

    .line 132
    :cond_5
    const/4 v7, -0x1

    .line 133
    :goto_2
    if-eqz v6, :cond_6

    .line 134
    .line 135
    if-ne p2, v7, :cond_6

    .line 136
    .line 137
    move-object v1, v2

    .line 138
    goto :goto_6

    .line 139
    :cond_6
    new-instance v2, Lbtj;

    .line 140
    .line 141
    const/4 v6, 0x0

    .line 142
    invoke-direct {v2, p0, v7, v6}, Lbtj;-><init>(Lbua;ILacvx;)V

    .line 143
    .line 144
    .line 145
    if-eqz p1, :cond_7

    .line 146
    .line 147
    invoke-virtual {p0}, Lbua;->m()Lluk;

    .line 148
    .line 149
    .line 150
    move-result-object p1

    .line 151
    new-instance v3, Lbth;

    .line 152
    .line 153
    invoke-direct {v3, p0, v2, v6}, Lbth;-><init>(Lbua;Lacxw;Lacvx;)V

    .line 154
    .line 155
    .line 156
    iput-object v6, v0, Lbtg;->b:Ljava/lang/Object;

    .line 157
    .line 158
    iput-object v6, v0, Lbtg;->c:Ljava/lang/Object;

    .line 159
    .line 160
    iput-boolean v5, v0, Lbtg;->a:Z

    .line 161
    .line 162
    iput p2, v0, Lbtg;->d:I

    .line 163
    .line 164
    iput v7, v0, Lbtg;->e:I

    .line 165
    .line 166
    iput v4, v0, Lbtg;->h:I

    .line 167
    .line 168
    invoke-virtual {p1, v3, v0}, Lluk;->j(Lacxs;Lacvx;)Ljava/lang/Object;

    .line 169
    .line 170
    .line 171
    move-result-object p2

    .line 172
    if-eq p2, v1, :cond_8

    .line 173
    .line 174
    :goto_3
    check-cast p2, Lactk;

    .line 175
    .line 176
    goto :goto_5

    .line 177
    :cond_7
    invoke-virtual {p0}, Lbua;->m()Lluk;

    .line 178
    .line 179
    .line 180
    move-result-object p1

    .line 181
    new-instance v4, Lbti;

    .line 182
    .line 183
    invoke-direct {v4, p0, v2, v6}, Lbti;-><init>(Lbua;Lacxw;Lacvx;)V

    .line 184
    .line 185
    .line 186
    iput-object v6, v0, Lbtg;->b:Ljava/lang/Object;

    .line 187
    .line 188
    iput-object v6, v0, Lbtg;->c:Ljava/lang/Object;

    .line 189
    .line 190
    const/4 v2, 0x0

    .line 191
    iput-boolean v2, v0, Lbtg;->a:Z

    .line 192
    .line 193
    iput p2, v0, Lbtg;->d:I

    .line 194
    .line 195
    iput v7, v0, Lbtg;->e:I

    .line 196
    .line 197
    iput v3, v0, Lbtg;->h:I

    .line 198
    .line 199
    invoke-virtual {p1, v4, v0}, Lluk;->k(Lacxw;Lacvx;)Ljava/lang/Object;

    .line 200
    .line 201
    .line 202
    move-result-object p2

    .line 203
    if-eq p2, v1, :cond_8

    .line 204
    .line 205
    :goto_4
    check-cast p2, Lactk;

    .line 206
    .line 207
    :goto_5
    iget-object p1, p2, Lactk;->a:Ljava/lang/Object;

    .line 208
    .line 209
    move-object v1, p1

    .line 210
    check-cast v1, Lbut;

    .line 211
    .line 212
    iget-object p1, p2, Lactk;->b:Ljava/lang/Object;

    .line 213
    .line 214
    check-cast p1, Ljava/lang/Boolean;

    .line 215
    .line 216
    invoke-virtual {p1}, Ljava/lang/Boolean;->booleanValue()Z

    .line 217
    .line 218
    .line 219
    move-result p1

    .line 220
    if-eqz p1, :cond_8

    .line 221
    .line 222
    iget-object p0, p0, Lbua;->i:Llhc;

    .line 223
    .line 224
    invoke-virtual {p0, v1}, Llhc;->w(Lbut;)Lbut;

    .line 225
    .line 226
    .line 227
    :cond_8
    :goto_6
    return-object v1

    .line 228
    :cond_9
    new-instance p0, Ljava/lang/IllegalStateException;

    .line 229
    .line 230
    const-string p1, "This is a bug in DataStore. Please file a bug at: https://issuetracker.google.com/issues/new?component=907884&template=1466542"

    .line 231
    .line 232
    invoke-direct {p0, p1}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 233
    .line 234
    .line 235
    throw p0
.end method

.method public final e(Lacvx;)Ljava/lang/Object;
    .locals 3

    .line 1
    new-instance v0, Lbtk;

    .line 2
    .line 3
    const/4 v1, 0x0

    .line 4
    const/4 v2, 0x0

    .line 5
    invoke-direct {v0, p0, v1, v2}, Lbtk;-><init>(Lbua;Lacvx;I)V

    .line 6
    .line 7
    .line 8
    invoke-static {v0, p1}, Lccz;->m(Lacxs;Lacvx;)Ljava/lang/Object;

    .line 9
    .line 10
    .line 11
    move-result-object p0

    .line 12
    return-object p0
.end method

.method public final f(ZLacxw;Lacvx;)Ljava/lang/Object;
    .locals 11

    .line 1
    instance-of v0, p3, Lbtl;

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    move-object v0, p3

    .line 6
    check-cast v0, Lbtl;

    .line 7
    .line 8
    iget v1, v0, Lbtl;->e:I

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
    iput v1, v0, Lbtl;->e:I

    .line 18
    .line 19
    goto :goto_0

    .line 20
    :cond_0
    new-instance v0, Lbtl;

    .line 21
    .line 22
    invoke-direct {v0, p0, p3}, Lbtl;-><init>(Lbua;Lacvx;)V

    .line 23
    .line 24
    .line 25
    :goto_0
    iget-object p3, v0, Lbtl;->c:Ljava/lang/Object;

    .line 26
    .line 27
    sget-object v1, Lacwf;->a:Lacwf;

    .line 28
    .line 29
    iget v2, v0, Lbtl;->e:I

    .line 30
    .line 31
    const/4 v3, 0x0

    .line 32
    const/4 v4, 0x2

    .line 33
    const/4 v5, 0x1

    .line 34
    if-eqz v2, :cond_3

    .line 35
    .line 36
    if-eq v2, v5, :cond_2

    .line 37
    .line 38
    if-ne v2, v4, :cond_1

    .line 39
    .line 40
    invoke-static {p3}, Lacsp;->P(Ljava/lang/Object;)V

    .line 41
    .line 42
    .line 43
    goto :goto_2

    .line 44
    :cond_1
    new-instance p0, Ljava/lang/IllegalStateException;

    .line 45
    .line 46
    const-string p1, "call to \'resume\' before \'invoke\' with coroutine"

    .line 47
    .line 48
    invoke-direct {p0, p1}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 49
    .line 50
    .line 51
    throw p0

    .line 52
    :cond_2
    iget-boolean p1, v0, Lbtl;->a:Z

    .line 53
    .line 54
    iget-object p2, v0, Lbtl;->b:Ljava/lang/Object;

    .line 55
    .line 56
    invoke-static {p3}, Lacsp;->P(Ljava/lang/Object;)V

    .line 57
    .line 58
    .line 59
    goto :goto_1

    .line 60
    :cond_3
    invoke-static {p3}, Lacsp;->P(Ljava/lang/Object;)V

    .line 61
    .line 62
    .line 63
    iput-object p2, v0, Lbtl;->b:Ljava/lang/Object;

    .line 64
    .line 65
    iput-boolean p1, v0, Lbtl;->a:Z

    .line 66
    .line 67
    iput v5, v0, Lbtl;->e:I

    .line 68
    .line 69
    move-object p3, v3

    .line 70
    :goto_1
    move v8, p1

    .line 71
    move-object v9, p2

    .line 72
    iget-object p1, p0, Lbua;->c:Ladci;

    .line 73
    .line 74
    move-object v7, p3

    .line 75
    check-cast v7, Lair;

    .line 76
    .line 77
    new-instance v5, Lbtp;

    .line 78
    .line 79
    const/4 v10, 0x0

    .line 80
    move-object v6, p0

    .line 81
    invoke-direct/range {v5 .. v10}, Lbtp;-><init>(Lbua;Lair;ZLacxw;Lacvx;)V

    .line 82
    .line 83
    .line 84
    iput-object v3, v0, Lbtl;->b:Ljava/lang/Object;

    .line 85
    .line 86
    iput-boolean v8, v0, Lbtl;->a:Z

    .line 87
    .line 88
    iput v4, v0, Lbtl;->e:I

    .line 89
    .line 90
    check-cast p1, Ladlb;

    .line 91
    .line 92
    iget-object p0, p1, Ladlb;->a:Lacwc;

    .line 93
    .line 94
    invoke-static {p0, v5, v0}, Lacyz;->j(Lacwc;Lacxw;Lacvx;)Ljava/lang/Object;

    .line 95
    .line 96
    .line 97
    move-result-object p3

    .line 98
    if-ne p3, v1, :cond_4

    .line 99
    .line 100
    move-object p3, v1

    .line 101
    :cond_4
    :goto_2
    return-object p3
.end method

.method public final g(Lacxw;Lacvx;)Ljava/lang/Object;
    .locals 3

    .line 1
    iget-object v0, p0, Lbua;->c:Ladci;

    .line 2
    .line 3
    check-cast v0, Ladlb;

    .line 4
    .line 5
    iget-object v0, v0, Ladlb;->a:Lacwc;

    .line 6
    .line 7
    invoke-static {v0}, Lacyz;->D(Lacwc;)V

    .line 8
    .line 9
    .line 10
    new-instance v0, Lbts;

    .line 11
    .line 12
    const/4 v1, 0x0

    .line 13
    const/4 v2, 0x2

    .line 14
    invoke-direct {v0, p0, p1, v1, v2}, Lbts;-><init>(Lbua;Lacxw;Lacvx;I)V

    .line 15
    .line 16
    .line 17
    invoke-static {v0, p2}, Lccz;->m(Lacxs;Lacvx;)Ljava/lang/Object;

    .line 18
    .line 19
    .line 20
    move-result-object p0

    .line 21
    return-object p0
.end method

.method public final h(Ljava/lang/Object;ZLacvx;)Ljava/lang/Object;
    .locals 10

    .line 1
    instance-of v0, p3, Lbtx;

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    move-object v0, p3

    .line 6
    check-cast v0, Lbtx;

    .line 7
    .line 8
    iget v1, v0, Lbtx;->c:I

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
    iput v1, v0, Lbtx;->c:I

    .line 18
    .line 19
    goto :goto_0

    .line 20
    :cond_0
    new-instance v0, Lbtx;

    .line 21
    .line 22
    invoke-direct {v0, p0, p3}, Lbtx;-><init>(Lbua;Lacvx;)V

    .line 23
    .line 24
    .line 25
    :goto_0
    iget-object p3, v0, Lbtx;->a:Ljava/lang/Object;

    .line 26
    .line 27
    sget-object v1, Lacwf;->a:Lacwf;

    .line 28
    .line 29
    iget v2, v0, Lbtx;->c:I

    .line 30
    .line 31
    const/4 v3, 0x1

    .line 32
    if-eqz v2, :cond_2

    .line 33
    .line 34
    if-ne v2, v3, :cond_1

    .line 35
    .line 36
    iget-object p0, v0, Lbtx;->d:Lacyv;

    .line 37
    .line 38
    invoke-static {p3}, Lacsp;->P(Ljava/lang/Object;)V

    .line 39
    .line 40
    .line 41
    goto :goto_1

    .line 42
    :cond_1
    new-instance p0, Ljava/lang/IllegalStateException;

    .line 43
    .line 44
    const-string p1, "call to \'resume\' before \'invoke\' with coroutine"

    .line 45
    .line 46
    invoke-direct {p0, p1}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 47
    .line 48
    .line 49
    throw p0

    .line 50
    :cond_2
    invoke-static {p3}, Lacsp;->P(Ljava/lang/Object;)V

    .line 51
    .line 52
    .line 53
    new-instance v6, Lacyv;

    .line 54
    .line 55
    invoke-direct {v6}, Ljava/lang/Object;-><init>()V

    .line 56
    .line 57
    .line 58
    invoke-virtual {p0}, Lbua;->i()Lbui;

    .line 59
    .line 60
    .line 61
    move-result-object p3

    .line 62
    new-instance v4, Lbtz;

    .line 63
    .line 64
    const/4 v9, 0x0

    .line 65
    move-object v5, p0

    .line 66
    move-object v7, p1

    .line 67
    move v8, p2

    .line 68
    invoke-direct/range {v4 .. v9}, Lbtz;-><init>(Lbua;Lacyv;Ljava/lang/Object;ZLacvx;)V

    .line 69
    .line 70
    .line 71
    iput-object v6, v0, Lbtx;->d:Lacyv;

    .line 72
    .line 73
    iput v3, v0, Lbtx;->c:I

    .line 74
    .line 75
    invoke-virtual {p3, v4, v0}, Lbui;->c(Lacxw;Lacvx;)Ljava/lang/Object;

    .line 76
    .line 77
    .line 78
    move-result-object p0

    .line 79
    if-eq p0, v1, :cond_3

    .line 80
    .line 81
    move-object p0, v6

    .line 82
    :goto_1
    iget p0, p0, Lacyv;->a:I

    .line 83
    .line 84
    new-instance v1, Ljava/lang/Integer;

    .line 85
    .line 86
    invoke-direct {v1, p0}, Ljava/lang/Integer;-><init>(I)V

    .line 87
    .line 88
    .line 89
    :cond_3
    return-object v1
.end method

.method public final i()Lbui;
    .locals 0

    .line 1
    iget-object p0, p0, Lbua;->e:Lacth;

    .line 2
    .line 3
    invoke-interface {p0}, Lacth;->a()Ljava/lang/Object;

    .line 4
    .line 5
    .line 6
    move-result-object p0

    .line 7
    check-cast p0, Lbui;

    .line 8
    .line 9
    return-object p0
.end method

.method public final j(Lacvx;)Ljava/lang/Object;
    .locals 2

    .line 1
    new-instance v0, Lbtf;

    .line 2
    .line 3
    const/4 v1, 0x0

    .line 4
    invoke-direct {v0, p0, v1}, Lbtf;-><init>(Lbua;Lacvx;)V

    .line 5
    .line 6
    .line 7
    invoke-static {v0, p1}, Lccz;->m(Lacxs;Lacvx;)Ljava/lang/Object;

    .line 8
    .line 9
    .line 10
    move-result-object p0

    .line 11
    sget-object p1, Lacwf;->a:Lacwf;

    .line 12
    .line 13
    if-eq p0, p1, :cond_0

    .line 14
    .line 15
    sget-object p0, Lactx;->a:Lactx;

    .line 16
    .line 17
    :cond_0
    return-object p0
.end method

.method public final k(Lacvx;)Ljava/lang/Object;
    .locals 5

    .line 1
    instance-of v0, p1, Lbtq;

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    move-object v0, p1

    .line 6
    check-cast v0, Lbtq;

    .line 7
    .line 8
    iget v1, v0, Lbtq;->c:I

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
    iput v1, v0, Lbtq;->c:I

    .line 18
    .line 19
    goto :goto_0

    .line 20
    :cond_0
    new-instance v0, Lbtq;

    .line 21
    .line 22
    invoke-direct {v0, p0, p1}, Lbtq;-><init>(Lbua;Lacvx;)V

    .line 23
    .line 24
    .line 25
    :goto_0
    iget-object p1, v0, Lbtq;->a:Ljava/lang/Object;

    .line 26
    .line 27
    sget-object v1, Lacwf;->a:Lacwf;

    .line 28
    .line 29
    iget v2, v0, Lbtq;->c:I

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
    :try_start_0
    invoke-static {p1}, Lacsp;->P(Ljava/lang/Object;)V
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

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
    iget-object p1, p0, Lbua;->i:Llhc;

    .line 59
    .line 60
    invoke-virtual {p1}, Llhc;->v()Lbut;

    .line 61
    .line 62
    .line 63
    move-result-object p1

    .line 64
    instance-of p1, p1, Lbul;

    .line 65
    .line 66
    if-nez p1, :cond_5

    .line 67
    .line 68
    :try_start_1
    iput v4, v0, Lbtq;->c:I

    .line 69
    .line 70
    invoke-virtual {p0, v0}, Lbua;->j(Lacvx;)Ljava/lang/Object;

    .line 71
    .line 72
    .line 73
    move-result-object p1
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 74
    if-eq p1, v1, :cond_4

    .line 75
    .line 76
    :goto_1
    iput v3, v0, Lbtq;->c:I

    .line 77
    .line 78
    const/4 p1, 0x0

    .line 79
    invoke-virtual {p0, p1, v0}, Lbua;->d(ZLacvx;)Ljava/lang/Object;

    .line 80
    .line 81
    .line 82
    move-result-object p1

    .line 83
    if-ne p1, v1, :cond_6

    .line 84
    .line 85
    :cond_4
    move-object p1, v1

    .line 86
    goto :goto_2

    .line 87
    :catchall_0
    move-exception p0

    .line 88
    new-instance p1, Lbun;

    .line 89
    .line 90
    const/4 v0, -0x1

    .line 91
    invoke-direct {p1, p0, v0}, Lbun;-><init>(Ljava/lang/Throwable;I)V

    .line 92
    .line 93
    .line 94
    goto :goto_2

    .line 95
    :cond_5
    iget-object p0, p0, Lbua;->i:Llhc;

    .line 96
    .line 97
    invoke-virtual {p0}, Llhc;->v()Lbut;

    .line 98
    .line 99
    .line 100
    move-result-object p1

    .line 101
    :cond_6
    :goto_2
    return-object p1
.end method

.method public final l(Lacxw;Lacwc;Lair;Lacvx;)Ljava/lang/Object;
    .locals 7

    .line 1
    invoke-virtual {p0}, Lbua;->m()Lluk;

    .line 2
    .line 3
    .line 4
    move-result-object v0

    .line 5
    new-instance v1, Lbtv;

    .line 6
    .line 7
    const/4 v6, 0x0

    .line 8
    move-object v2, p0

    .line 9
    move-object v5, p1

    .line 10
    move-object v4, p2

    .line 11
    move-object v3, p3

    .line 12
    invoke-direct/range {v1 .. v6}, Lbtv;-><init>(Lbua;Lair;Lacwc;Lacxw;Lacvx;)V

    .line 13
    .line 14
    .line 15
    invoke-virtual {v0, v1, p4}, Lluk;->j(Lacxs;Lacvx;)Ljava/lang/Object;

    .line 16
    .line 17
    .line 18
    move-result-object p0

    .line 19
    return-object p0
.end method

.method public final m()Lluk;
    .locals 0

    .line 1
    iget-object p0, p0, Lbua;->f:Lacth;

    .line 2
    .line 3
    invoke-interface {p0}, Lacth;->a()Ljava/lang/Object;

    .line 4
    .line 5
    .line 6
    move-result-object p0

    .line 7
    check-cast p0, Lluk;

    .line 8
    .line 9
    return-object p0
.end method

.method public final n(Lvet;Lacvx;)Ljava/lang/Object;
    .locals 4

    .line 1
    instance-of v0, p2, Lbsz;

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    move-object v0, p2

    .line 6
    check-cast v0, Lbsz;

    .line 7
    .line 8
    iget v1, v0, Lbsz;->c:I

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
    iput v1, v0, Lbsz;->c:I

    .line 18
    .line 19
    goto :goto_0

    .line 20
    :cond_0
    new-instance v0, Lbsz;

    .line 21
    .line 22
    invoke-direct {v0, p0, p2}, Lbsz;-><init>(Lbua;Lacvx;)V

    .line 23
    .line 24
    .line 25
    :goto_0
    iget-object p2, v0, Lbsz;->a:Ljava/lang/Object;

    .line 26
    .line 27
    sget-object v1, Lacwf;->a:Lacwf;

    .line 28
    .line 29
    iget v2, v0, Lbsz;->c:I

    .line 30
    .line 31
    const/4 v3, 0x1

    .line 32
    if-eqz v2, :cond_2

    .line 33
    .line 34
    if-ne v2, v3, :cond_1

    .line 35
    .line 36
    invoke-static {p2}, Lacsp;->P(Ljava/lang/Object;)V

    .line 37
    .line 38
    .line 39
    goto :goto_1

    .line 40
    :cond_1
    new-instance p0, Ljava/lang/IllegalStateException;

    .line 41
    .line 42
    const-string p1, "call to \'resume\' before \'invoke\' with coroutine"

    .line 43
    .line 44
    invoke-direct {p0, p1}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 45
    .line 46
    .line 47
    throw p0

    .line 48
    :cond_2
    invoke-static {p2}, Lacsp;->P(Ljava/lang/Object;)V

    .line 49
    .line 50
    .line 51
    iget-object p2, p1, Lvet;->c:Ljava/lang/Object;

    .line 52
    .line 53
    new-instance p2, Lbtb;

    .line 54
    .line 55
    const/4 v2, 0x0

    .line 56
    invoke-direct {p2, p0, p1, v2}, Lbtb;-><init>(Lbua;Lvet;Lacvx;)V

    .line 57
    .line 58
    .line 59
    iput v3, v0, Lbsz;->c:I

    .line 60
    .line 61
    invoke-static {p2, v0}, Lccz;->m(Lacxs;Lacvx;)Ljava/lang/Object;

    .line 62
    .line 63
    .line 64
    move-result-object p0

    .line 65
    if-eq p0, v1, :cond_3

    .line 66
    .line 67
    :goto_1
    sget-object v1, Lactx;->a:Lactx;

    .line 68
    .line 69
    :cond_3
    return-object v1
.end method
