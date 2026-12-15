.class public final Lzvb;
.super Lacop;
.source "PG"


# direct methods
.method public constructor <init>(Labza;Labyz;)V
    .locals 1

    .line 1
    const-string v0, "channel"

    .line 2
    .line 3
    invoke-static {p1, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    const-string v0, "callOptions"

    .line 7
    .line 8
    invoke-static {p2, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 9
    .line 10
    .line 11
    invoke-direct {p0, p1, p2}, Lacop;-><init>(Labza;Labyz;)V

    .line 12
    .line 13
    .line 14
    return-void
.end method


# virtual methods
.method public final synthetic a(Labza;Labyz;)Lacrs;
    .locals 0

    .line 1
    new-instance p0, Lzvb;

    .line 2
    .line 3
    invoke-direct {p0, p1, p2}, Lzvb;-><init>(Labza;Labyz;)V

    .line 4
    .line 5
    .line 6
    return-object p0
.end method

.method public final b(Lzus;Lacca;Lacvx;)Ljava/lang/Object;
    .locals 7

    .line 1
    instance-of v0, p3, Lzva;

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    move-object v0, p3

    .line 6
    check-cast v0, Lzva;

    .line 7
    .line 8
    iget v1, v0, Lzva;->c:I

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
    iput v1, v0, Lzva;->c:I

    .line 18
    .line 19
    goto :goto_0

    .line 20
    :cond_0
    new-instance v0, Lzva;

    .line 21
    .line 22
    invoke-direct {v0, p0, p3}, Lzva;-><init>(Lzvb;Lacvx;)V

    .line 23
    .line 24
    .line 25
    :goto_0
    iget-object p3, v0, Lzva;->a:Ljava/lang/Object;

    .line 26
    .line 27
    sget-object v1, Lacwf;->a:Lacwf;

    .line 28
    .line 29
    iget v2, v0, Lzva;->c:I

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
    invoke-static {p3}, Lacsp;->P(Ljava/lang/Object;)V

    .line 37
    .line 38
    .line 39
    goto :goto_3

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
    invoke-static {p3}, Lacsp;->P(Ljava/lang/Object;)V

    .line 49
    .line 50
    .line 51
    iget-object p3, p0, Lacrs;->a:Labza;

    .line 52
    .line 53
    sget-object v2, Lzuz;->a:Lacce;

    .line 54
    .line 55
    if-nez v2, :cond_4

    .line 56
    .line 57
    const-class v4, Lzuz;

    .line 58
    .line 59
    monitor-enter v4

    .line 60
    :try_start_0
    sget-object v2, Lzuz;->a:Lacce;

    .line 61
    .line 62
    if-nez v2, :cond_3

    .line 63
    .line 64
    invoke-static {}, Lacce;->c()Laccb;

    .line 65
    .line 66
    .line 67
    move-result-object v2

    .line 68
    sget-object v5, Laccd;->a:Laccd;

    .line 69
    .line 70
    iput-object v5, v2, Laccb;->c:Laccd;

    .line 71
    .line 72
    const-string v5, "google.internal.abuse.ondevicesafety.v2.ProtectedDownloadService"

    .line 73
    .line 74
    const-string v6, "GetManifestConfig"

    .line 75
    .line 76
    invoke-static {v5, v6}, Lacce;->b(Ljava/lang/String;Ljava/lang/String;)Ljava/lang/String;

    .line 77
    .line 78
    .line 79
    move-result-object v5

    .line 80
    iput-object v5, v2, Laccb;->d:Ljava/lang/String;

    .line 81
    .line 82
    invoke-virtual {v2}, Laccb;->b()V

    .line 83
    .line 84
    .line 85
    sget-object v5, Lzus;->a:Lzus;

    .line 86
    .line 87
    sget-object v6, Lacro;->a:Laawt;

    .line 88
    .line 89
    new-instance v6, Lacrm;

    .line 90
    .line 91
    invoke-direct {v6, v5}, Lacrm;-><init>(Laayi;)V

    .line 92
    .line 93
    .line 94
    iput-object v6, v2, Laccb;->a:Laccc;

    .line 95
    .line 96
    sget-object v5, Lzut;->a:Lzut;

    .line 97
    .line 98
    new-instance v6, Lacrm;

    .line 99
    .line 100
    invoke-direct {v6, v5}, Lacrm;-><init>(Laayi;)V

    .line 101
    .line 102
    .line 103
    iput-object v6, v2, Laccb;->b:Laccc;

    .line 104
    .line 105
    invoke-virtual {v2}, Laccb;->a()Lacce;

    .line 106
    .line 107
    .line 108
    move-result-object v2

    .line 109
    sput-object v2, Lzuz;->a:Lacce;

    .line 110
    .line 111
    :cond_3
    monitor-exit v4

    .line 112
    goto :goto_2

    .line 113
    :goto_1
    monitor-exit v4
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 114
    throw p0

    .line 115
    :catchall_0
    move-exception p0

    .line 116
    goto :goto_1

    .line 117
    :cond_4
    :goto_2
    iget-object p0, p0, Lacrs;->b:Labyz;

    .line 118
    .line 119
    iput v3, v0, Lzva;->c:I

    .line 120
    .line 121
    iget-object v3, v2, Lacce;->a:Laccd;

    .line 122
    .line 123
    sget-object v4, Laccd;->a:Laccd;

    .line 124
    .line 125
    if-ne v3, v4, :cond_6

    .line 126
    .line 127
    new-instance v3, Lacos;

    .line 128
    .line 129
    invoke-direct {v3, p1}, Lacos;-><init>(Ljava/lang/Object;)V

    .line 130
    .line 131
    .line 132
    invoke-static {p3, v2, p0, p2, v3}, Lacnw;->b(Labza;Lacce;Labyz;Lacca;Lacot;)Ladhd;

    .line 133
    .line 134
    .line 135
    move-result-object p0

    .line 136
    new-instance p1, Lacoy;

    .line 137
    .line 138
    const/4 p2, 0x0

    .line 139
    const/4 p3, 0x0

    .line 140
    invoke-direct {p1, p0, v2, p2, p3}, Lacoy;-><init>(Ladhd;Ljava/lang/Object;Lacvx;I)V

    .line 141
    .line 142
    .line 143
    new-instance p0, Ladgv;

    .line 144
    .line 145
    invoke-direct {p0, p1}, Ladgv;-><init>(Lacxw;)V

    .line 146
    .line 147
    .line 148
    invoke-static {p0, v0}, Lacyo;->aI(Ladhd;Lacvx;)Ljava/lang/Object;

    .line 149
    .line 150
    .line 151
    move-result-object p3

    .line 152
    if-eq p3, v1, :cond_5

    .line 153
    .line 154
    :goto_3
    const-string p0, "unaryRpc(...)"

    .line 155
    .line 156
    invoke-static {p3, p0}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 157
    .line 158
    .line 159
    move-object v1, p3

    .line 160
    :cond_5
    return-object v1

    .line 161
    :cond_6
    const-string p0, "Expected a unary RPC method, but got "

    .line 162
    .line 163
    invoke-static {v2}, Ljava/util/Objects;->toString(Ljava/lang/Object;)Ljava/lang/String;

    .line 164
    .line 165
    .line 166
    invoke-virtual {v2}, Ljava/lang/Object;->toString()Ljava/lang/String;

    .line 167
    .line 168
    .line 169
    move-result-object p1

    .line 170
    invoke-virtual {p0, p1}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 171
    .line 172
    .line 173
    move-result-object p0

    .line 174
    new-instance p1, Ljava/lang/IllegalArgumentException;

    .line 175
    .line 176
    invoke-direct {p1, p0}, Ljava/lang/IllegalArgumentException;-><init>(Ljava/lang/String;)V

    .line 177
    .line 178
    .line 179
    throw p1
.end method
