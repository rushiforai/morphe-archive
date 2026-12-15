.class public final Lvk;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lwo;


# instance fields
.field public volatile a:Lamc;

.field private final b:Lth;

.field private final c:Lwb;

.field private final d:Lwn;

.field private final e:Lsf;

.field private f:Lwu;

.field private volatile g:I

.field private h:Ladby;

.field private final i:Laalt;


# direct methods
.method public constructor <init>(Lth;Lwb;Laalt;Lwn;Lsf;)V
    .locals 1

    .line 1
    const-string v0, "cameraProperties"

    .line 2
    .line 3
    invoke-static {p1, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    const-string v0, "state3AControl"

    .line 7
    .line 8
    invoke-static {p2, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 9
    .line 10
    .line 11
    const-string v0, "threads"

    .line 12
    .line 13
    invoke-static {p3, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 14
    .line 15
    .line 16
    const-string v0, "torchControl"

    .line 17
    .line 18
    invoke-static {p4, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 19
    .line 20
    .line 21
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 22
    .line 23
    .line 24
    iput-object p1, p0, Lvk;->b:Lth;

    .line 25
    .line 26
    iput-object p2, p0, Lvk;->c:Lwb;

    .line 27
    .line 28
    iput-object p3, p0, Lvk;->i:Laalt;

    .line 29
    .line 30
    iput-object p4, p0, Lvk;->d:Lwn;

    .line 31
    .line 32
    iput-object p5, p0, Lvk;->e:Lsf;

    .line 33
    .line 34
    const/4 p1, 0x2

    .line 35
    iput p1, p0, Lvk;->g:I

    .line 36
    .line 37
    sget-object p0, Lactx;->a:Lactx;

    .line 38
    .line 39
    invoke-static {p0}, Ladcl;->q(Ljava/lang/Object;)Ladby;

    .line 40
    .line 41
    .line 42
    return-void
.end method

.method private final h()V
    .locals 3

    .line 1
    iget-object v0, p0, Lvk;->h:Ladby;

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    new-instance v1, Lakk;

    .line 6
    .line 7
    const-string v2, "There is a new flash mode being set or camera was closed"

    .line 8
    .line 9
    invoke-direct {v1, v2}, Lakk;-><init>(Ljava/lang/String;)V

    .line 10
    .line 11
    .line 12
    invoke-virtual {v0, v1}, Ladby;->c(Ljava/lang/Throwable;)Z

    .line 13
    .line 14
    .line 15
    :cond_0
    const/4 v0, 0x0

    .line 16
    iput-object v0, p0, Lvk;->h:Ladby;

    .line 17
    .line 18
    return-void
.end method


# virtual methods
.method public final c(JLacvx;)Ljava/lang/Object;
    .locals 10

    .line 1
    instance-of v0, p3, Lvd;

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    move-object v0, p3

    .line 6
    check-cast v0, Lvd;

    .line 7
    .line 8
    iget v1, v0, Lvd;->d:I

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
    iput v1, v0, Lvd;->d:I

    .line 18
    .line 19
    goto :goto_0

    .line 20
    :cond_0
    new-instance v0, Lvd;

    .line 21
    .line 22
    invoke-direct {v0, p0, p3}, Lvd;-><init>(Lvk;Lacvx;)V

    .line 23
    .line 24
    .line 25
    :goto_0
    iget-object p3, v0, Lvd;->b:Ljava/lang/Object;

    .line 26
    .line 27
    sget-object v1, Lacwf;->a:Lacwf;

    .line 28
    .line 29
    iget v2, v0, Lvd;->d:I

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
    iget-wide p1, v0, Lvd;->a:J

    .line 37
    .line 38
    iget-object v0, v0, Lvd;->e:Ladby;

    .line 39
    .line 40
    invoke-static {p3}, Lacsp;->P(Ljava/lang/Object;)V

    .line 41
    .line 42
    .line 43
    move-object v7, p0

    .line 44
    move-wide v2, p1

    .line 45
    move-object v1, v0

    .line 46
    goto :goto_1

    .line 47
    :cond_1
    new-instance p0, Ljava/lang/IllegalStateException;

    .line 48
    .line 49
    const-string p1, "call to \'resume\' before \'invoke\' with coroutine"

    .line 50
    .line 51
    invoke-direct {p0, p1}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 52
    .line 53
    .line 54
    throw p0

    .line 55
    :cond_2
    invoke-static {p3}, Lacsp;->P(Ljava/lang/Object;)V

    .line 56
    .line 57
    .line 58
    new-instance p3, Ladby;

    .line 59
    .line 60
    invoke-direct {p3}, Ladby;-><init>()V

    .line 61
    .line 62
    .line 63
    new-instance v8, Lavm;

    .line 64
    .line 65
    invoke-direct {v8, p3, v3}, Lavm;-><init>(Ljava/lang/Object;I)V

    .line 66
    .line 67
    .line 68
    sget-object v2, Ladcx;->a:Ladcf;

    .line 69
    .line 70
    sget-object v2, Ladly;->a:Ladej;

    .line 71
    .line 72
    new-instance v4, Lve;

    .line 73
    .line 74
    const/4 v9, 0x0

    .line 75
    move-object v7, p0

    .line 76
    move-wide v5, p1

    .line 77
    invoke-direct/range {v4 .. v9}, Lve;-><init>(JLvk;Lamd;Lacvx;)V

    .line 78
    .line 79
    .line 80
    iput-object p3, v0, Lvd;->e:Ladby;

    .line 81
    .line 82
    iput-wide v5, v0, Lvd;->a:J

    .line 83
    .line 84
    iput v3, v0, Lvd;->d:I

    .line 85
    .line 86
    invoke-static {v2, v4, v0}, Lacyz;->j(Lacwc;Lacxw;Lacvx;)Ljava/lang/Object;

    .line 87
    .line 88
    .line 89
    move-result-object p0

    .line 90
    if-eq p0, v1, :cond_3

    .line 91
    .line 92
    move-object v1, p3

    .line 93
    move-wide v2, v5

    .line 94
    :goto_1
    iget-object p0, v7, Lvk;->i:Laalt;

    .line 95
    .line 96
    new-instance v0, Lvf;

    .line 97
    .line 98
    const/4 v4, 0x0

    .line 99
    const/4 v5, 0x0

    .line 100
    invoke-direct/range {v0 .. v5}, Lvf;-><init>(Ladby;JLacvx;I)V

    .line 101
    .line 102
    .line 103
    iget-object p0, p0, Laalt;->c:Ljava/lang/Object;

    .line 104
    .line 105
    const/4 p1, 0x0

    .line 106
    const/4 p2, 0x3

    .line 107
    const/4 p3, 0x0

    .line 108
    invoke-static {p0, p3, p1, v0, p2}, Lacyz;->m(Ladci;Lacwc;ILacxw;I)Ladco;

    .line 109
    .line 110
    .line 111
    move-result-object v1

    .line 112
    :cond_3
    return-object v1
.end method

.method public final d(Lacvx;)Ljava/lang/Object;
    .locals 6

    .line 1
    instance-of v0, p1, Lvg;

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    move-object v0, p1

    .line 6
    check-cast v0, Lvg;

    .line 7
    .line 8
    iget v1, v0, Lvg;->d:I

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
    iput v1, v0, Lvg;->d:I

    .line 18
    .line 19
    goto :goto_0

    .line 20
    :cond_0
    new-instance v0, Lvg;

    .line 21
    .line 22
    invoke-direct {v0, p0, p1}, Lvg;-><init>(Lvk;Lacvx;)V

    .line 23
    .line 24
    .line 25
    :goto_0
    iget-object p1, v0, Lvg;->b:Ljava/lang/Object;

    .line 26
    .line 27
    sget-object v1, Lacwf;->a:Lacwf;

    .line 28
    .line 29
    iget v2, v0, Lvg;->d:I

    .line 30
    .line 31
    const/4 v3, 0x3

    .line 32
    const-string v4, "CXCP"

    .line 33
    .line 34
    const/4 v5, 0x1

    .line 35
    if-eqz v2, :cond_2

    .line 36
    .line 37
    if-ne v2, v5, :cond_1

    .line 38
    .line 39
    iget p0, v0, Lvg;->a:I

    .line 40
    .line 41
    invoke-static {p1}, Lacsp;->P(Ljava/lang/Object;)V

    .line 42
    .line 43
    .line 44
    goto :goto_1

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
    invoke-static {p1}, Lacsp;->P(Ljava/lang/Object;)V

    .line 54
    .line 55
    .line 56
    invoke-static {v4, v3}, Lamq;->f(Ljava/lang/String;I)Z

    .line 57
    .line 58
    .line 59
    iget p1, p0, Lvk;->g:I

    .line 60
    .line 61
    iget-object p0, p0, Lvk;->h:Ladby;

    .line 62
    .line 63
    if-nez p0, :cond_3

    .line 64
    .line 65
    sget-object p0, Lactx;->a:Lactx;

    .line 66
    .line 67
    invoke-static {p0}, Ladcl;->q(Ljava/lang/Object;)Ladby;

    .line 68
    .line 69
    .line 70
    move-result-object p0

    .line 71
    :cond_3
    iput p1, v0, Lvg;->a:I

    .line 72
    .line 73
    iput v5, v0, Lvg;->d:I

    .line 74
    .line 75
    invoke-interface {p0, v0}, Ladco;->o(Lacvx;)Ljava/lang/Object;

    .line 76
    .line 77
    .line 78
    move-result-object p0

    .line 79
    if-eq p0, v1, :cond_4

    .line 80
    .line 81
    move p0, p1

    .line 82
    :goto_1
    invoke-static {v4, v3}, Lamq;->f(Ljava/lang/String;I)Z

    .line 83
    .line 84
    .line 85
    new-instance v1, Ljava/lang/Integer;

    .line 86
    .line 87
    invoke-direct {v1, p0}, Ljava/lang/Integer;-><init>(I)V

    .line 88
    .line 89
    .line 90
    :cond_4
    return-object v1
.end method

.method public final dq()V
    .locals 2

    .line 1
    const/4 v0, 0x2

    .line 2
    iput v0, p0, Lvk;->g:I

    .line 3
    .line 4
    const/4 v1, 0x0

    .line 5
    iput-object v1, p0, Lvk;->a:Lamc;

    .line 6
    .line 7
    invoke-direct {p0}, Lvk;->h()V

    .line 8
    .line 9
    .line 10
    const/4 v1, 0x1

    .line 11
    invoke-virtual {p0, v0, v1}, Lvk;->g(IZ)V

    .line 12
    .line 13
    .line 14
    return-void
.end method

.method public final dr(Lwu;)V
    .locals 1

    .line 1
    iput-object p1, p0, Lvk;->f:Lwu;

    .line 2
    .line 3
    iget p1, p0, Lvk;->g:I

    .line 4
    .line 5
    const/4 v0, 0x0

    .line 6
    invoke-virtual {p0, p1, v0}, Lvk;->g(IZ)V

    .line 7
    .line 8
    .line 9
    return-void
.end method

.method public final e(Lahe;Lacvx;)Ljava/lang/Object;
    .locals 10

    .line 1
    instance-of v0, p2, Lvh;

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    move-object v0, p2

    .line 6
    check-cast v0, Lvh;

    .line 7
    .line 8
    iget v1, v0, Lvh;->f:I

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
    iput v1, v0, Lvh;->f:I

    .line 18
    .line 19
    goto :goto_0

    .line 20
    :cond_0
    new-instance v0, Lvh;

    .line 21
    .line 22
    invoke-direct {v0, p0, p2}, Lvh;-><init>(Lvk;Lacvx;)V

    .line 23
    .line 24
    .line 25
    :goto_0
    iget-object p2, v0, Lvh;->d:Ljava/lang/Object;

    .line 26
    .line 27
    sget-object v1, Lacwf;->a:Lacwf;

    .line 28
    .line 29
    iget v2, v0, Lvh;->f:I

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
    iget-object p0, v0, Lvh;->c:Ljava/lang/Object;

    .line 40
    .line 41
    check-cast p0, Lahe;

    .line 42
    .line 43
    invoke-static {p2}, Lacsp;->P(Ljava/lang/Object;)V

    .line 44
    .line 45
    .line 46
    goto/16 :goto_4

    .line 47
    .line 48
    :cond_1
    new-instance p0, Ljava/lang/IllegalStateException;

    .line 49
    .line 50
    const-string p1, "call to \'resume\' before \'invoke\' with coroutine"

    .line 51
    .line 52
    invoke-direct {p0, p1}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 53
    .line 54
    .line 55
    throw p0

    .line 56
    :cond_2
    iget-object p1, v0, Lvh;->c:Ljava/lang/Object;

    .line 57
    .line 58
    iget-object v2, v0, Lvh;->b:Ljava/lang/Object;

    .line 59
    .line 60
    iget-object v5, v0, Lvh;->a:Ljava/lang/Object;

    .line 61
    .line 62
    iget-object v6, v0, Lvh;->g:Lahe;

    .line 63
    .line 64
    invoke-static {p2}, Lacsp;->P(Ljava/lang/Object;)V

    .line 65
    .line 66
    .line 67
    goto :goto_1

    .line 68
    :cond_3
    invoke-static {p2}, Lacsp;->P(Ljava/lang/Object;)V

    .line 69
    .line 70
    .line 71
    iget-object v5, p0, Lvk;->f:Lwu;

    .line 72
    .line 73
    new-instance p2, Ljava/util/ArrayList;

    .line 74
    .line 75
    invoke-direct {p2}, Ljava/util/ArrayList;-><init>()V

    .line 76
    .line 77
    .line 78
    sget-object v2, Ljava/util/concurrent/TimeUnit;->SECONDS:Ljava/util/concurrent/TimeUnit;

    .line 79
    .line 80
    iput-object p1, v0, Lvh;->g:Lahe;

    .line 81
    .line 82
    iput-object v5, v0, Lvh;->a:Ljava/lang/Object;

    .line 83
    .line 84
    iput-object p2, v0, Lvh;->b:Ljava/lang/Object;

    .line 85
    .line 86
    iput-object p2, v0, Lvh;->c:Ljava/lang/Object;

    .line 87
    .line 88
    iput v4, v0, Lvh;->f:I

    .line 89
    .line 90
    const-wide/16 v6, 0xbb8

    .line 91
    .line 92
    invoke-virtual {p0, v6, v7, v0}, Lvk;->c(JLacvx;)Ljava/lang/Object;

    .line 93
    .line 94
    .line 95
    move-result-object v2

    .line 96
    if-eq v2, v1, :cond_9

    .line 97
    .line 98
    move-object v6, p1

    .line 99
    move-object p1, p2

    .line 100
    move-object p2, v2

    .line 101
    move-object v2, p1

    .line 102
    :goto_1
    invoke-interface {p1, p2}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 103
    .line 104
    .line 105
    iget-object p1, p0, Lvk;->f:Lwu;

    .line 106
    .line 107
    const/4 p2, 0x0

    .line 108
    if-eq p1, v5, :cond_4

    .line 109
    .line 110
    move-object v6, p2

    .line 111
    :cond_4
    iget-object p1, p0, Lvk;->b:Lth;

    .line 112
    .line 113
    invoke-interface {p1}, Lth;->a()Lzk;

    .line 114
    .line 115
    .line 116
    move-result-object p1

    .line 117
    invoke-static {p1}, La;->bL(Lzk;)Z

    .line 118
    .line 119
    .line 120
    move-result p1

    .line 121
    const-string v5, "CXCP"

    .line 122
    .line 123
    const/4 v7, 0x3

    .line 124
    invoke-static {v5, v7}, Lamq;->f(Ljava/lang/String;I)Z

    .line 125
    .line 126
    .line 127
    if-nez p1, :cond_5

    .line 128
    .line 129
    move-object p1, p2

    .line 130
    goto :goto_2

    .line 131
    :cond_5
    iget-object p1, p0, Lvk;->c:Lwb;

    .line 132
    .line 133
    invoke-virtual {p1, v4, v6}, Lwb;->h(ZLahe;)Ladco;

    .line 134
    .line 135
    .line 136
    move-result-object p1

    .line 137
    invoke-static {v5, v7}, Lamq;->f(Ljava/lang/String;I)Z

    .line 138
    .line 139
    .line 140
    new-instance v8, Lpl;

    .line 141
    .line 142
    const/4 v9, 0x5

    .line 143
    invoke-direct {v8, v9}, Lpl;-><init>(I)V

    .line 144
    .line 145
    .line 146
    invoke-interface {p1, v8}, Ladco;->z(Lacxs;)V

    .line 147
    .line 148
    .line 149
    :goto_2
    if-eqz p1, :cond_6

    .line 150
    .line 151
    invoke-interface {v2, p1}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 152
    .line 153
    .line 154
    :cond_6
    iget-object p1, p0, Lvk;->e:Lsf;

    .line 155
    .line 156
    invoke-static {v5, v7}, Lamq;->f(Ljava/lang/String;I)Z

    .line 157
    .line 158
    .line 159
    invoke-interface {p1}, Lsf;->a()Z

    .line 160
    .line 161
    .line 162
    move-result p1

    .line 163
    if-nez p1, :cond_7

    .line 164
    .line 165
    move-object p0, p2

    .line 166
    goto :goto_3

    .line 167
    :cond_7
    iget-object p0, p0, Lvk;->d:Lwn;

    .line 168
    .line 169
    invoke-virtual {p0, v3, v4, v4, v6}, Lwn;->c(IZZLahe;)Ladco;

    .line 170
    .line 171
    .line 172
    move-result-object p0

    .line 173
    invoke-static {v5, v7}, Lamq;->f(Ljava/lang/String;I)Z

    .line 174
    .line 175
    .line 176
    new-instance p1, Lpl;

    .line 177
    .line 178
    const/4 v4, 0x6

    .line 179
    invoke-direct {p1, v4}, Lpl;-><init>(I)V

    .line 180
    .line 181
    .line 182
    invoke-interface {p0, p1}, Ladco;->z(Lacxs;)V

    .line 183
    .line 184
    .line 185
    :goto_3
    if-eqz p0, :cond_8

    .line 186
    .line 187
    invoke-interface {v2, p0}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 188
    .line 189
    .line 190
    :cond_8
    iput-object p2, v0, Lvh;->g:Lahe;

    .line 191
    .line 192
    iput-object p2, v0, Lvh;->a:Ljava/lang/Object;

    .line 193
    .line 194
    iput-object p2, v0, Lvh;->b:Ljava/lang/Object;

    .line 195
    .line 196
    iput-object p2, v0, Lvh;->c:Ljava/lang/Object;

    .line 197
    .line 198
    iput v3, v0, Lvh;->f:I

    .line 199
    .line 200
    invoke-static {v2, v0}, Lzyt;->d(Ljava/util/Collection;Lacvx;)Ljava/lang/Object;

    .line 201
    .line 202
    .line 203
    move-result-object p0

    .line 204
    if-eq p0, v1, :cond_9

    .line 205
    .line 206
    :goto_4
    sget-object v1, Lactx;->a:Lactx;

    .line 207
    .line 208
    :cond_9
    return-object v1
.end method

.method public final f(Lahe;Lacvx;)Ljava/lang/Object;
    .locals 7

    .line 1
    instance-of v0, p2, Lvi;

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    move-object v0, p2

    .line 6
    check-cast v0, Lvi;

    .line 7
    .line 8
    iget v1, v0, Lvi;->d:I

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
    iput v1, v0, Lvi;->d:I

    .line 18
    .line 19
    goto :goto_0

    .line 20
    :cond_0
    new-instance v0, Lvi;

    .line 21
    .line 22
    invoke-direct {v0, p0, p2}, Lvi;-><init>(Lvk;Lacvx;)V

    .line 23
    .line 24
    .line 25
    :goto_0
    iget-object p2, v0, Lvi;->b:Ljava/lang/Object;

    .line 26
    .line 27
    sget-object v1, Lacwf;->a:Lacwf;

    .line 28
    .line 29
    iget v2, v0, Lvi;->d:I

    .line 30
    .line 31
    const/4 v3, 0x0

    .line 32
    const/4 v4, 0x0

    .line 33
    const/4 v5, 0x1

    .line 34
    if-eqz v2, :cond_2

    .line 35
    .line 36
    if-ne v2, v5, :cond_1

    .line 37
    .line 38
    iget-object p1, v0, Lvi;->a:Ljava/lang/Object;

    .line 39
    .line 40
    iget-object v0, v0, Lvi;->e:Lahe;

    .line 41
    .line 42
    invoke-static {p2}, Lacsp;->P(Ljava/lang/Object;)V

    .line 43
    .line 44
    .line 45
    goto :goto_1

    .line 46
    :cond_1
    new-instance p0, Ljava/lang/IllegalStateException;

    .line 47
    .line 48
    const-string p1, "call to \'resume\' before \'invoke\' with coroutine"

    .line 49
    .line 50
    invoke-direct {p0, p1}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 51
    .line 52
    .line 53
    throw p0

    .line 54
    :cond_2
    invoke-static {p2}, Lacsp;->P(Ljava/lang/Object;)V

    .line 55
    .line 56
    .line 57
    iget-object p2, p0, Lvk;->f:Lwu;

    .line 58
    .line 59
    sget-object v2, Ladcx;->a:Ladcf;

    .line 60
    .line 61
    sget-object v2, Ladly;->a:Ladej;

    .line 62
    .line 63
    new-instance v6, Lvj;

    .line 64
    .line 65
    invoke-direct {v6, p0, v3, v4}, Lvj;-><init>(Lvk;Lacvx;I)V

    .line 66
    .line 67
    .line 68
    iput-object p1, v0, Lvi;->e:Lahe;

    .line 69
    .line 70
    iput-object p2, v0, Lvi;->a:Ljava/lang/Object;

    .line 71
    .line 72
    iput v5, v0, Lvi;->d:I

    .line 73
    .line 74
    invoke-static {v2, v6, v0}, Lacyz;->j(Lacwc;Lacxw;Lacvx;)Ljava/lang/Object;

    .line 75
    .line 76
    .line 77
    move-result-object v0

    .line 78
    if-eq v0, v1, :cond_6

    .line 79
    .line 80
    move-object v0, p1

    .line 81
    move-object p1, p2

    .line 82
    :goto_1
    iget-object p2, p0, Lvk;->f:Lwu;

    .line 83
    .line 84
    if-ne p2, p1, :cond_3

    .line 85
    .line 86
    move-object v3, v0

    .line 87
    :cond_3
    iget-object p1, p0, Lvk;->b:Lth;

    .line 88
    .line 89
    invoke-interface {p1}, Lth;->a()Lzk;

    .line 90
    .line 91
    .line 92
    move-result-object p1

    .line 93
    invoke-static {p1}, La;->bL(Lzk;)Z

    .line 94
    .line 95
    .line 96
    move-result p1

    .line 97
    if-eqz p1, :cond_4

    .line 98
    .line 99
    iget-object p1, p0, Lvk;->c:Lwb;

    .line 100
    .line 101
    invoke-virtual {p1, v4, v3}, Lwb;->h(ZLahe;)Ladco;

    .line 102
    .line 103
    .line 104
    :cond_4
    iget-object p1, p0, Lvk;->e:Lsf;

    .line 105
    .line 106
    invoke-interface {p1}, Lsf;->a()Z

    .line 107
    .line 108
    .line 109
    move-result p1

    .line 110
    if-eqz p1, :cond_5

    .line 111
    .line 112
    iget-object p0, p0, Lvk;->d:Lwn;

    .line 113
    .line 114
    invoke-virtual {p0, v4, v5, v5, v3}, Lwn;->c(IZZLahe;)Ladco;

    .line 115
    .line 116
    .line 117
    :cond_5
    sget-object v1, Lactx;->a:Lactx;

    .line 118
    .line 119
    :cond_6
    return-object v1
.end method

.method public final g(IZ)V
    .locals 2

    .line 1
    const-string v0, "CXCP"

    .line 2
    .line 3
    const/4 v1, 0x3

    .line 4
    invoke-static {v0, v1}, Lamq;->f(Ljava/lang/String;I)Z

    .line 5
    .line 6
    .line 7
    move-result v0

    .line 8
    if-eqz v0, :cond_0

    .line 9
    .line 10
    iget-object v0, p0, Lvk;->f:Lwu;

    .line 11
    .line 12
    invoke-static {v0}, Ljava/util/Objects;->toString(Ljava/lang/Object;)Ljava/lang/String;

    .line 13
    .line 14
    .line 15
    :cond_0
    new-instance v0, Ladby;

    .line 16
    .line 17
    invoke-direct {v0}, Ladby;-><init>()V

    .line 18
    .line 19
    .line 20
    iget-object v1, p0, Lvk;->f:Lwu;

    .line 21
    .line 22
    if-eqz v1, :cond_3

    .line 23
    .line 24
    iput p1, p0, Lvk;->g:I

    .line 25
    .line 26
    if-eqz p2, :cond_1

    .line 27
    .line 28
    invoke-direct {p0}, Lvk;->h()V

    .line 29
    .line 30
    .line 31
    goto :goto_0

    .line 32
    :cond_1
    iget-object p2, p0, Lvk;->h:Ladby;

    .line 33
    .line 34
    if-eqz p2, :cond_2

    .line 35
    .line 36
    invoke-static {v0, p2}, Ljz;->G(Ladco;Ladby;)V

    .line 37
    .line 38
    .line 39
    :cond_2
    :goto_0
    iput-object v0, p0, Lvk;->h:Ladby;

    .line 40
    .line 41
    iget-object p0, p0, Lvk;->c:Lwb;

    .line 42
    .line 43
    iget-object p2, p0, Lwb;->b:Ljava/lang/Object;

    .line 44
    .line 45
    monitor-enter p2

    .line 46
    :try_start_0
    iput p1, p0, Lwb;->f:I
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 47
    .line 48
    monitor-exit p2

    .line 49
    const/4 p1, 0x0

    .line 50
    invoke-virtual {p0, p1}, Lwb;->i(Lahe;)Ladco;

    .line 51
    .line 52
    .line 53
    move-result-object p0

    .line 54
    new-instance p1, Ltc;

    .line 55
    .line 56
    const/4 p2, 0x7

    .line 57
    invoke-direct {p1, v0, p2}, Ltc;-><init>(Ljava/lang/Object;I)V

    .line 58
    .line 59
    .line 60
    invoke-interface {p0, p1}, Ladco;->z(Lacxs;)V

    .line 61
    .line 62
    .line 63
    goto :goto_1

    .line 64
    :catchall_0
    move-exception p0

    .line 65
    monitor-exit p2

    .line 66
    throw p0

    .line 67
    :cond_3
    new-instance p0, Lakk;

    .line 68
    .line 69
    const-string p1, "Camera is not active."

    .line 70
    .line 71
    invoke-direct {p0, p1}, Lakk;-><init>(Ljava/lang/String;)V

    .line 72
    .line 73
    .line 74
    invoke-virtual {v0, p0}, Ladby;->c(Ljava/lang/Throwable;)Z

    .line 75
    .line 76
    .line 77
    :goto_1
    return-void
.end method
