.class public final Laee;
.super Ljava/lang/Object;
.source "PG"


# instance fields
.field public final a:Ladci;

.field public final b:Lafu;

.field public final c:Lagb;

.field private final d:Ladm;

.field private final e:Laeh;

.field private final f:Ljava/util/Set;

.field private final g:Ljava/util/List;

.field private final h:Lzpm;

.field private final i:Laxn;


# direct methods
.method public constructor <init>(Lagr;Lafu;Ladm;Laxn;Laeh;Lzpm;)V
    .locals 1

    .line 1
    const-string v0, "permissions"

    .line 2
    .line 3
    invoke-static {p1, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    const-string p1, "retryingCameraStateOpener"

    .line 7
    .line 8
    invoke-static {p2, p1}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 9
    .line 10
    .line 11
    const-string p1, "camera2DeviceCloser"

    .line 12
    .line 13
    invoke-static {p3, p1}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 14
    .line 15
    .line 16
    const-string p1, "camera2ErrorProcessor"

    .line 17
    .line 18
    invoke-static {p4, p1}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 19
    .line 20
    .line 21
    const-string p1, "camera2SystemState"

    .line 22
    .line 23
    invoke-static {p5, p1}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 24
    .line 25
    .line 26
    const-string p1, "threads"

    .line 27
    .line 28
    invoke-static {p6, p1}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 29
    .line 30
    .line 31
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 32
    .line 33
    .line 34
    iput-object p2, p0, Laee;->b:Lafu;

    .line 35
    .line 36
    iput-object p3, p0, Laee;->d:Ladm;

    .line 37
    .line 38
    iput-object p4, p0, Laee;->i:Laxn;

    .line 39
    .line 40
    iput-object p5, p0, Laee;->e:Laeh;

    .line 41
    .line 42
    iput-object p6, p0, Laee;->h:Lzpm;

    .line 43
    .line 44
    iget-object p1, p6, Lzpm;->g:Ljava/lang/Object;

    .line 45
    .line 46
    iput-object p1, p0, Laee;->a:Ladci;

    .line 47
    .line 48
    new-instance p2, Lagb;

    .line 49
    .line 50
    new-instance p3, Laec;

    .line 51
    .line 52
    invoke-direct {p3, p0}, Laec;-><init>(Ljava/lang/Object;)V

    .line 53
    .line 54
    .line 55
    new-instance p4, Ladfw;

    .line 56
    .line 57
    const/4 p5, 0x1

    .line 58
    const/4 p6, 0x0

    .line 59
    invoke-direct {p4, p0, p5, p6}, Ladfw;-><init>(Ljava/lang/Object;I[B)V

    .line 60
    .line 61
    .line 62
    new-instance p5, Lpl;

    .line 63
    .line 64
    const/16 v0, 0xa

    .line 65
    .line 66
    invoke-direct {p5, v0}, Lpl;-><init>(I)V

    .line 67
    .line 68
    .line 69
    invoke-direct {p2, p3, p5, p4}, Lagb;-><init>(Lacxw;Lacxs;Lacxx;)V

    .line 70
    .line 71
    .line 72
    iget-object p3, p2, Lagb;->c:Ljava/lang/Object;

    .line 73
    .line 74
    check-cast p3, Ladbd;

    .line 75
    .line 76
    invoke-virtual {p3}, Ladbd;->b()Z

    .line 77
    .line 78
    .line 79
    move-result p3

    .line 80
    if-eqz p3, :cond_1

    .line 81
    .line 82
    new-instance p3, Lpi;

    .line 83
    .line 84
    const/16 p4, 0x13

    .line 85
    .line 86
    invoke-direct {p3, p2, p6, p4}, Lpi;-><init>(Lagb;Lacvx;I)V

    .line 87
    .line 88
    .line 89
    const/4 p4, 0x3

    .line 90
    const/4 p5, 0x0

    .line 91
    invoke-static {p1, p6, p5, p3, p4}, Lacyz;->n(Ladci;Lacwc;ILacxw;I)Ladds;

    .line 92
    .line 93
    .line 94
    move-result-object p1

    .line 95
    invoke-interface {p1}, Ladds;->v()Z

    .line 96
    .line 97
    .line 98
    move-result p1

    .line 99
    if-eqz p1, :cond_0

    .line 100
    .line 101
    invoke-virtual {p2, p6}, Lagb;->g(Ljava/lang/Throwable;)V

    .line 102
    .line 103
    .line 104
    :cond_0
    iput-object p2, p0, Laee;->c:Lagb;

    .line 105
    .line 106
    new-instance p1, Ljava/util/LinkedHashSet;

    .line 107
    .line 108
    invoke-direct {p1}, Ljava/util/LinkedHashSet;-><init>()V

    .line 109
    .line 110
    .line 111
    iput-object p1, p0, Laee;->f:Ljava/util/Set;

    .line 112
    .line 113
    new-instance p1, Ljava/util/ArrayList;

    .line 114
    .line 115
    invoke-direct {p1}, Ljava/util/ArrayList;-><init>()V

    .line 116
    .line 117
    .line 118
    iput-object p1, p0, Laee;->g:Ljava/util/List;

    .line 119
    .line 120
    return-void

    .line 121
    :cond_1
    new-instance p0, Ljava/lang/IllegalStateException;

    .line 122
    .line 123
    const-string p1, "PruningProcessingQueue cannot be re-started!"

    .line 124
    .line 125
    invoke-direct {p0, p1}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 126
    .line 127
    .line 128
    throw p0
.end method

.method public static final h(Lagq;)V
    .locals 1

    .line 1
    instance-of v0, p0, Lafr;

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    check-cast p0, Lafr;

    .line 6
    .line 7
    iget-object p0, p0, Lafr;->a:Laga;

    .line 8
    .line 9
    const/4 v0, 0x0

    .line 10
    invoke-virtual {p0, v0}, Laga;->a(Lza;)V

    .line 11
    .line 12
    .line 13
    :cond_0
    return-void
.end method

.method private final i(Ljava/util/List;)Ljava/lang/Object;
    .locals 2

    .line 1
    invoke-interface {p1}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 2
    .line 3
    .line 4
    move-result-object p1

    .line 5
    :goto_0
    invoke-interface {p1}, Ljava/util/Iterator;->hasNext()Z

    .line 6
    .line 7
    .line 8
    move-result v0

    .line 9
    if-eqz v0, :cond_0

    .line 10
    .line 11
    invoke-interface {p1}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 12
    .line 13
    .line 14
    move-result-object v0

    .line 15
    check-cast v0, Laxn;

    .line 16
    .line 17
    iget-object v1, v0, Laxn;->b:Ljava/lang/Object;

    .line 18
    .line 19
    invoke-interface {v1}, Lagy;->b()V

    .line 20
    .line 21
    .line 22
    iget-object v1, p0, Laee;->g:Ljava/util/List;

    .line 23
    .line 24
    invoke-interface {v1, v0}, Ljava/util/List;->remove(Ljava/lang/Object;)Z

    .line 25
    .line 26
    .line 27
    goto :goto_0

    .line 28
    :cond_0
    sget-object p0, Lactx;->a:Lactx;

    .line 29
    .line 30
    return-object p0
.end method


# virtual methods
.method public final a(Ljava/util/Set;Lacvx;)Ljava/lang/Object;
    .locals 8

    .line 1
    instance-of v0, p2, Ladw;

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    move-object v0, p2

    .line 6
    check-cast v0, Ladw;

    .line 7
    .line 8
    iget v1, v0, Ladw;->h:I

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
    iput v1, v0, Ladw;->h:I

    .line 18
    .line 19
    goto :goto_0

    .line 20
    :cond_0
    new-instance v0, Ladw;

    .line 21
    .line 22
    invoke-direct {v0, p0, p2}, Ladw;-><init>(Laee;Lacvx;)V

    .line 23
    .line 24
    .line 25
    :goto_0
    iget-object p2, v0, Ladw;->f:Ljava/lang/Object;

    .line 26
    .line 27
    sget-object v1, Lacwf;->a:Lacwf;

    .line 28
    .line 29
    iget v2, v0, Ladw;->h:I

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
    iget-object p1, v0, Ladw;->e:Ljava/lang/Object;

    .line 37
    .line 38
    iget-object p1, v0, Ladw;->d:Ljava/lang/Object;

    .line 39
    .line 40
    iget-object p1, v0, Ladw;->i:Laxn;

    .line 41
    .line 42
    iget-object v2, v0, Ladw;->c:Ljava/lang/Object;

    .line 43
    .line 44
    iget-object v4, v0, Ladw;->b:Ljava/lang/Object;

    .line 45
    .line 46
    iget-object v4, v0, Ladw;->a:Ljava/lang/Object;

    .line 47
    .line 48
    invoke-static {p2}, Lacsp;->P(Ljava/lang/Object;)V

    .line 49
    .line 50
    .line 51
    goto/16 :goto_5

    .line 52
    .line 53
    :cond_1
    new-instance p0, Ljava/lang/IllegalStateException;

    .line 54
    .line 55
    const-string p1, "call to \'resume\' before \'invoke\' with coroutine"

    .line 56
    .line 57
    invoke-direct {p0, p1}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 58
    .line 59
    .line 60
    throw p0

    .line 61
    :cond_2
    invoke-static {p2}, Lacsp;->P(Ljava/lang/Object;)V

    .line 62
    .line 63
    .line 64
    iget-object p2, p0, Laee;->g:Ljava/util/List;

    .line 65
    .line 66
    new-instance v2, Ljava/util/ArrayList;

    .line 67
    .line 68
    invoke-direct {v2}, Ljava/util/ArrayList;-><init>()V

    .line 69
    .line 70
    .line 71
    invoke-interface {p2}, Ljava/lang/Iterable;->iterator()Ljava/util/Iterator;

    .line 72
    .line 73
    .line 74
    move-result-object p2

    .line 75
    :goto_1
    invoke-interface {p2}, Ljava/util/Iterator;->hasNext()Z

    .line 76
    .line 77
    .line 78
    move-result v4

    .line 79
    if-eqz v4, :cond_4

    .line 80
    .line 81
    invoke-interface {p2}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 82
    .line 83
    .line 84
    move-result-object v4

    .line 85
    move-object v5, v4

    .line 86
    check-cast v5, Laxn;

    .line 87
    .line 88
    iget-object v5, v5, Laxn;->c:Ljava/lang/Object;

    .line 89
    .line 90
    check-cast v5, Lafr;

    .line 91
    .line 92
    iget-object v5, v5, Lafr;->a:Laga;

    .line 93
    .line 94
    iget-object v5, v5, Laga;->a:Ljava/lang/String;

    .line 95
    .line 96
    new-instance v6, Laju;

    .line 97
    .line 98
    invoke-direct {v6, v5}, Laju;-><init>(Ljava/lang/String;)V

    .line 99
    .line 100
    .line 101
    invoke-interface {p1, v6}, Ljava/util/Set;->contains(Ljava/lang/Object;)Z

    .line 102
    .line 103
    .line 104
    move-result v5

    .line 105
    if-eqz v5, :cond_3

    .line 106
    .line 107
    invoke-interface {v2, v4}, Ljava/util/Collection;->add(Ljava/lang/Object;)Z

    .line 108
    .line 109
    .line 110
    :cond_3
    goto :goto_1

    .line 111
    :cond_4
    invoke-interface {v2}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 112
    .line 113
    .line 114
    move-result-object p1

    .line 115
    move-object v2, p1

    .line 116
    :goto_2
    invoke-interface {v2}, Ljava/util/Iterator;->hasNext()Z

    .line 117
    .line 118
    .line 119
    move-result p1

    .line 120
    if-eqz p1, :cond_9

    .line 121
    .line 122
    invoke-interface {v2}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 123
    .line 124
    .line 125
    move-result-object p1

    .line 126
    check-cast p1, Laxn;

    .line 127
    .line 128
    iget-object p2, p1, Laxn;->c:Ljava/lang/Object;

    .line 129
    .line 130
    check-cast p2, Lafr;

    .line 131
    .line 132
    iget-object v4, p2, Lafr;->a:Laga;

    .line 133
    .line 134
    iget-object v5, v4, Laga;->a:Ljava/lang/String;

    .line 135
    .line 136
    new-instance v6, Laju;

    .line 137
    .line 138
    invoke-direct {v6, v5}, Laju;-><init>(Ljava/lang/String;)V

    .line 139
    .line 140
    .line 141
    invoke-static {v6}, Lzws;->aj(Ljava/lang/Object;)Ljava/util/List;

    .line 142
    .line 143
    .line 144
    move-result-object v5

    .line 145
    iget-object p2, p2, Lafr;->b:Ljava/util/List;

    .line 146
    .line 147
    invoke-static {v5, p2}, Lzws;->aW(Ljava/util/Collection;Ljava/lang/Iterable;)Ljava/util/List;

    .line 148
    .line 149
    .line 150
    move-result-object p2

    .line 151
    invoke-interface {p2}, Ljava/util/Collection;->isEmpty()Z

    .line 152
    .line 153
    .line 154
    move-result v5

    .line 155
    if-nez v5, :cond_8

    .line 156
    .line 157
    invoke-interface {p2}, Ljava/lang/Iterable;->iterator()Ljava/util/Iterator;

    .line 158
    .line 159
    .line 160
    move-result-object p2

    .line 161
    :goto_3
    invoke-interface {p2}, Ljava/util/Iterator;->hasNext()Z

    .line 162
    .line 163
    .line 164
    move-result v5

    .line 165
    if-eqz v5, :cond_8

    .line 166
    .line 167
    invoke-interface {p2}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 168
    .line 169
    .line 170
    move-result-object v5

    .line 171
    check-cast v5, Laju;

    .line 172
    .line 173
    iget-object v5, v5, Laju;->a:Ljava/lang/String;

    .line 174
    .line 175
    iget-object v6, p0, Laee;->f:Ljava/util/Set;

    .line 176
    .line 177
    instance-of v7, v6, Ljava/util/Collection;

    .line 178
    .line 179
    if-eqz v7, :cond_5

    .line 180
    .line 181
    invoke-interface {v6}, Ljava/util/Collection;->isEmpty()Z

    .line 182
    .line 183
    .line 184
    move-result v7

    .line 185
    if-nez v7, :cond_7

    .line 186
    .line 187
    :cond_5
    invoke-interface {v6}, Ljava/lang/Iterable;->iterator()Ljava/util/Iterator;

    .line 188
    .line 189
    .line 190
    move-result-object v6

    .line 191
    :goto_4
    invoke-interface {v6}, Ljava/util/Iterator;->hasNext()Z

    .line 192
    .line 193
    .line 194
    move-result v7

    .line 195
    if-eqz v7, :cond_7

    .line 196
    .line 197
    invoke-interface {v6}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 198
    .line 199
    .line 200
    move-result-object v7

    .line 201
    check-cast v7, Labn;

    .line 202
    .line 203
    invoke-virtual {v7}, Labn;->c()Ljava/lang/String;

    .line 204
    .line 205
    .line 206
    move-result-object v7

    .line 207
    invoke-static {v7, v5}, Lacyo;->k(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 208
    .line 209
    .line 210
    move-result v7

    .line 211
    if-eqz v7, :cond_6

    .line 212
    .line 213
    goto :goto_3

    .line 214
    :cond_6
    goto :goto_4

    .line 215
    :cond_7
    new-instance p0, Ljava/lang/IllegalStateException;

    .line 216
    .line 217
    const-string p1, "Check failed."

    .line 218
    .line 219
    invoke-direct {p0, p1}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 220
    .line 221
    .line 222
    throw p0

    .line 223
    :cond_8
    iget-object p2, p1, Laxn;->a:Ljava/lang/Object;

    .line 224
    .line 225
    iget-object v5, p1, Laxn;->b:Ljava/lang/Object;

    .line 226
    .line 227
    const/4 v6, 0x0

    .line 228
    iput-object v6, v0, Ladw;->a:Ljava/lang/Object;

    .line 229
    .line 230
    iput-object v6, v0, Ladw;->b:Ljava/lang/Object;

    .line 231
    .line 232
    iput-object v2, v0, Ladw;->c:Ljava/lang/Object;

    .line 233
    .line 234
    iput-object p1, v0, Ladw;->i:Laxn;

    .line 235
    .line 236
    iput-object v6, v0, Ladw;->d:Ljava/lang/Object;

    .line 237
    .line 238
    iput-object v6, v0, Ladw;->e:Ljava/lang/Object;

    .line 239
    .line 240
    iput v3, v0, Ladw;->h:I

    .line 241
    .line 242
    check-cast p2, Labn;

    .line 243
    .line 244
    invoke-virtual {p2, v4, v5}, Labn;->e(Laga;Lagy;)Ljava/lang/Object;

    .line 245
    .line 246
    .line 247
    move-result-object p2

    .line 248
    if-eq p2, v1, :cond_a

    .line 249
    .line 250
    :goto_5
    iget-object p2, p0, Laee;->g:Ljava/util/List;

    .line 251
    .line 252
    invoke-interface {p2, p1}, Ljava/util/List;->remove(Ljava/lang/Object;)Z

    .line 253
    .line 254
    .line 255
    goto/16 :goto_2

    .line 256
    .line 257
    :cond_9
    sget-object v1, Lactx;->a:Lactx;

    .line 258
    .line 259
    :cond_a
    return-object v1
.end method

.method public final b(Ljava/lang/String;Ljava/util/List;Lacxs;Ladco;Ladci;Lacvx;)Ljava/lang/Object;
    .locals 7

    .line 1
    instance-of v0, p6, Ladx;

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    move-object v0, p6

    .line 6
    check-cast v0, Ladx;

    .line 7
    .line 8
    iget v1, v0, Ladx;->f:I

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
    iput v1, v0, Ladx;->f:I

    .line 18
    .line 19
    goto :goto_0

    .line 20
    :cond_0
    new-instance v0, Ladx;

    .line 21
    .line 22
    invoke-direct {v0, p0, p6}, Ladx;-><init>(Laee;Lacvx;)V

    .line 23
    .line 24
    .line 25
    :goto_0
    move-object v5, v0

    .line 26
    iget-object p6, v5, Ladx;->d:Ljava/lang/Object;

    .line 27
    .line 28
    sget-object v6, Lacwf;->a:Lacwf;

    .line 29
    .line 30
    iget v0, v5, Ladx;->f:I

    .line 31
    .line 32
    const/4 v1, 0x1

    .line 33
    if-eqz v0, :cond_2

    .line 34
    .line 35
    if-ne v0, v1, :cond_1

    .line 36
    .line 37
    iget-object p5, v5, Ladx;->h:Ladlb;

    .line 38
    .line 39
    iget-object p1, v5, Ladx;->c:Ljava/lang/Object;

    .line 40
    .line 41
    iget-object p1, v5, Ladx;->b:Ljava/lang/Object;

    .line 42
    .line 43
    iget-object p2, v5, Ladx;->a:Ljava/lang/Object;

    .line 44
    .line 45
    iget-object p1, v5, Ladx;->g:Ljava/lang/String;

    .line 46
    .line 47
    invoke-static {p6}, Lacsp;->P(Ljava/lang/Object;)V

    .line 48
    .line 49
    .line 50
    goto :goto_1

    .line 51
    :cond_1
    new-instance p0, Ljava/lang/IllegalStateException;

    .line 52
    .line 53
    const-string p1, "call to \'resume\' before \'invoke\' with coroutine"

    .line 54
    .line 55
    invoke-direct {p0, p1}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 56
    .line 57
    .line 58
    throw p0

    .line 59
    :cond_2
    invoke-static {p6}, Lacsp;->P(Ljava/lang/Object;)V

    .line 60
    .line 61
    .line 62
    iget-object p6, p0, Laee;->e:Laeh;

    .line 63
    .line 64
    const-string v0, "cameraId"

    .line 65
    .line 66
    invoke-static {p1, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 67
    .line 68
    .line 69
    iget-object v2, p6, Laeh;->a:Ljava/lang/Object;

    .line 70
    .line 71
    monitor-enter v2

    .line 72
    :try_start_0
    iget-object v0, p6, Laeh;->e:Ljava/lang/Object;

    .line 73
    .line 74
    new-instance v3, Laju;

    .line 75
    .line 76
    invoke-direct {v3, p1}, Laju;-><init>(Ljava/lang/String;)V

    .line 77
    .line 78
    .line 79
    invoke-interface {v0, v3}, Ljava/util/Set;->add(Ljava/lang/Object;)Z

    .line 80
    .line 81
    .line 82
    iget v0, p6, Laeh;->b:I

    .line 83
    .line 84
    if-ne v0, v1, :cond_3

    .line 85
    .line 86
    const/4 v0, 0x2

    .line 87
    iput v0, p6, Laeh;->b:I

    .line 88
    .line 89
    const-string v0, "onCameraSystemStarting"
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_1

    .line 90
    .line 91
    :try_start_1
    invoke-static {v0}, Landroid/os/Trace;->beginSection(Ljava/lang/String;)V

    .line 92
    .line 93
    .line 94
    iget-object p6, p6, Laeh;->c:Ljava/lang/Object;
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 95
    .line 96
    :try_start_2
    invoke-static {}, Landroid/os/Trace;->endSection()V
    :try_end_2
    .catchall {:try_start_2 .. :try_end_2} :catchall_1

    .line 97
    .line 98
    .line 99
    :cond_3
    monitor-exit v2

    .line 100
    iget-object v0, p0, Laee;->b:Lafu;

    .line 101
    .line 102
    iget-object v2, p0, Laee;->d:Ladm;

    .line 103
    .line 104
    iput-object p1, v5, Ladx;->g:Ljava/lang/String;

    .line 105
    .line 106
    iput-object p2, v5, Ladx;->a:Ljava/lang/Object;

    .line 107
    .line 108
    const/4 p6, 0x0

    .line 109
    iput-object p6, v5, Ladx;->b:Ljava/lang/Object;

    .line 110
    .line 111
    iput-object p6, v5, Ladx;->c:Ljava/lang/Object;

    .line 112
    .line 113
    move-object p6, p5

    .line 114
    check-cast p6, Ladlb;

    .line 115
    .line 116
    iput-object p6, v5, Ladx;->h:Ladlb;

    .line 117
    .line 118
    iput v1, v5, Ladx;->f:I

    .line 119
    .line 120
    move-object v1, p1

    .line 121
    move-object v3, p3

    .line 122
    move-object v4, p4

    .line 123
    invoke-virtual/range {v0 .. v5}, Lafu;->a(Ljava/lang/String;Ladm;Lacxs;Ladco;Lacvx;)Ljava/lang/Object;

    .line 124
    .line 125
    .line 126
    move-result-object p6

    .line 127
    if-eq p6, v6, :cond_5

    .line 128
    .line 129
    move-object p1, v1

    .line 130
    :goto_1
    check-cast p6, Lafm;

    .line 131
    .line 132
    iget-object p3, p6, Lafm;->a:Laby;

    .line 133
    .line 134
    if-nez p3, :cond_4

    .line 135
    .line 136
    iget-object p0, p0, Laee;->e:Laeh;

    .line 137
    .line 138
    invoke-virtual {p0, p1}, Laeh;->b(Ljava/lang/String;)V

    .line 139
    .line 140
    .line 141
    iget-object p0, p6, Lafm;->b:Lza;

    .line 142
    .line 143
    new-instance v6, Ladq;

    .line 144
    .line 145
    invoke-direct {v6, p0}, Ladq;-><init>(Lza;)V

    .line 146
    .line 147
    .line 148
    goto :goto_2

    .line 149
    :cond_4
    new-instance v6, Ladr;

    .line 150
    .line 151
    new-instance p4, Labn;

    .line 152
    .line 153
    new-instance p6, Laju;

    .line 154
    .line 155
    invoke-direct {p6, p1}, Laju;-><init>(Ljava/lang/String;)V

    .line 156
    .line 157
    .line 158
    invoke-static {p2, p6}, Lzws;->aX(Ljava/util/Collection;Ljava/lang/Object;)Ljava/util/List;

    .line 159
    .line 160
    .line 161
    move-result-object p1

    .line 162
    invoke-static {p1}, Lzws;->bj(Ljava/lang/Iterable;)Ljava/util/Set;

    .line 163
    .line 164
    .line 165
    move-result-object p1

    .line 166
    new-instance p2, Ltc;

    .line 167
    .line 168
    const/16 p6, 0x14

    .line 169
    .line 170
    invoke-direct {p2, p0, p6}, Ltc;-><init>(Ljava/lang/Object;I)V

    .line 171
    .line 172
    .line 173
    invoke-direct {p4, p3, p1, p5, p2}, Labn;-><init>(Laby;Ljava/util/Set;Ladci;Lacxs;)V

    .line 174
    .line 175
    .line 176
    invoke-direct {v6, p4}, Ladr;-><init>(Labn;)V

    .line 177
    .line 178
    .line 179
    :cond_5
    :goto_2
    return-object v6

    .line 180
    :catchall_0
    move-exception v0

    .line 181
    move-object p0, v0

    .line 182
    :try_start_3
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 183
    .line 184
    .line 185
    throw p0
    :try_end_3
    .catchall {:try_start_3 .. :try_end_3} :catchall_1

    .line 186
    :catchall_1
    move-exception v0

    .line 187
    move-object p0, v0

    .line 188
    monitor-exit v2

    .line 189
    throw p0
.end method

.method public final c(Lafo;Lacvx;)Ljava/lang/Object;
    .locals 9

    .line 1
    instance-of v0, p2, Lady;

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    move-object v0, p2

    .line 6
    check-cast v0, Lady;

    .line 7
    .line 8
    iget v1, v0, Lady;->d:I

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
    iput v1, v0, Lady;->d:I

    .line 18
    .line 19
    goto :goto_0

    .line 20
    :cond_0
    new-instance v0, Lady;

    .line 21
    .line 22
    invoke-direct {v0, p0, p2}, Lady;-><init>(Laee;Lacvx;)V

    .line 23
    .line 24
    .line 25
    :goto_0
    iget-object p2, v0, Lady;->b:Ljava/lang/Object;

    .line 26
    .line 27
    sget-object v1, Lacwf;->a:Lacwf;

    .line 28
    .line 29
    iget v2, v0, Lady;->d:I

    .line 30
    .line 31
    const/4 v3, 0x2

    .line 32
    const/4 v4, 0x1

    .line 33
    const/4 v5, 0x0

    .line 34
    if-eqz v2, :cond_3

    .line 35
    .line 36
    if-eq v2, v4, :cond_2

    .line 37
    .line 38
    if-ne v2, v3, :cond_1

    .line 39
    .line 40
    iget-object p0, v0, Lady;->a:Ljava/lang/Object;

    .line 41
    .line 42
    iget-object p0, v0, Lady;->e:Lafo;

    .line 43
    .line 44
    invoke-static {p2}, Lacsp;->P(Ljava/lang/Object;)V

    .line 45
    .line 46
    .line 47
    goto :goto_3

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
    iget-object p0, v0, Lady;->a:Ljava/lang/Object;

    .line 57
    .line 58
    iget-object p1, v0, Lady;->e:Lafo;

    .line 59
    .line 60
    invoke-static {p2}, Lacsp;->P(Ljava/lang/Object;)V

    .line 61
    .line 62
    .line 63
    goto :goto_2

    .line 64
    :cond_3
    invoke-static {p2}, Lacsp;->P(Ljava/lang/Object;)V

    .line 65
    .line 66
    .line 67
    iget-object p2, p1, Lafo;->a:Labn;

    .line 68
    .line 69
    invoke-virtual {p2}, Labn;->c()Ljava/lang/String;

    .line 70
    .line 71
    .line 72
    iget-object v2, p0, Laee;->f:Ljava/util/Set;

    .line 73
    .line 74
    invoke-interface {v2, p2}, Ljava/util/Set;->contains(Ljava/lang/Object;)Z

    .line 75
    .line 76
    .line 77
    move-result v6

    .line 78
    if-eqz v6, :cond_4

    .line 79
    .line 80
    invoke-interface {v2, p2}, Ljava/util/Set;->remove(Ljava/lang/Object;)Z

    .line 81
    .line 82
    .line 83
    :cond_4
    iget-object v2, p0, Laee;->g:Ljava/util/List;

    .line 84
    .line 85
    new-instance v6, Ljava/util/ArrayList;

    .line 86
    .line 87
    invoke-direct {v6}, Ljava/util/ArrayList;-><init>()V

    .line 88
    .line 89
    .line 90
    invoke-interface {v2}, Ljava/lang/Iterable;->iterator()Ljava/util/Iterator;

    .line 91
    .line 92
    .line 93
    move-result-object v2

    .line 94
    :goto_1
    invoke-interface {v2}, Ljava/util/Iterator;->hasNext()Z

    .line 95
    .line 96
    .line 97
    move-result v7

    .line 98
    if-eqz v7, :cond_6

    .line 99
    .line 100
    invoke-interface {v2}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 101
    .line 102
    .line 103
    move-result-object v7

    .line 104
    move-object v8, v7

    .line 105
    check-cast v8, Laxn;

    .line 106
    .line 107
    iget-object v8, v8, Laxn;->a:Ljava/lang/Object;

    .line 108
    .line 109
    invoke-static {v8, p2}, Lacyo;->k(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 110
    .line 111
    .line 112
    move-result v8

    .line 113
    if-eqz v8, :cond_5

    .line 114
    .line 115
    invoke-interface {v6, v7}, Ljava/util/Collection;->add(Ljava/lang/Object;)Z

    .line 116
    .line 117
    .line 118
    :cond_5
    goto :goto_1

    .line 119
    :cond_6
    iput-object p1, v0, Lady;->e:Lafo;

    .line 120
    .line 121
    iput-object v5, v0, Lady;->a:Ljava/lang/Object;

    .line 122
    .line 123
    iput v4, v0, Lady;->d:I

    .line 124
    .line 125
    invoke-direct {p0, v6}, Laee;->i(Ljava/util/List;)Ljava/lang/Object;

    .line 126
    .line 127
    .line 128
    move-result-object p0

    .line 129
    if-eq p0, v1, :cond_7

    .line 130
    .line 131
    :goto_2
    iget-object p0, p1, Lafo;->a:Labn;

    .line 132
    .line 133
    invoke-virtual {p0}, Labn;->d()V

    .line 134
    .line 135
    .line 136
    iput-object v5, v0, Lady;->e:Lafo;

    .line 137
    .line 138
    iput-object v5, v0, Lady;->a:Ljava/lang/Object;

    .line 139
    .line 140
    iput v3, v0, Lady;->d:I

    .line 141
    .line 142
    invoke-virtual {p0, v0}, Labn;->b(Lacvx;)Ljava/lang/Object;

    .line 143
    .line 144
    .line 145
    move-result-object p0

    .line 146
    if-eq p0, v1, :cond_7

    .line 147
    .line 148
    :goto_3
    sget-object v1, Lactx;->a:Lactx;

    .line 149
    .line 150
    :cond_7
    return-object v1
.end method

.method public final d(Lafp;Lacvx;)Ljava/lang/Object;
    .locals 5

    .line 1
    instance-of v0, p2, Ladz;

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    move-object v0, p2

    .line 6
    check-cast v0, Ladz;

    .line 7
    .line 8
    iget v1, v0, Ladz;->e:I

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
    iput v1, v0, Ladz;->e:I

    .line 18
    .line 19
    goto :goto_0

    .line 20
    :cond_0
    new-instance v0, Ladz;

    .line 21
    .line 22
    invoke-direct {v0, p0, p2}, Ladz;-><init>(Laee;Lacvx;)V

    .line 23
    .line 24
    .line 25
    :goto_0
    iget-object p2, v0, Ladz;->c:Ljava/lang/Object;

    .line 26
    .line 27
    sget-object v1, Lacwf;->a:Lacwf;

    .line 28
    .line 29
    iget v2, v0, Ladz;->e:I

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
    iget-object p1, v0, Ladz;->b:Ljava/lang/Object;

    .line 40
    .line 41
    iget-object p1, v0, Ladz;->a:Ljava/lang/Object;

    .line 42
    .line 43
    iget-object v2, v0, Ladz;->f:Lafp;

    .line 44
    .line 45
    invoke-static {p2}, Lacsp;->P(Ljava/lang/Object;)V

    .line 46
    .line 47
    .line 48
    goto :goto_3

    .line 49
    :cond_1
    new-instance p0, Ljava/lang/IllegalStateException;

    .line 50
    .line 51
    const-string p1, "call to \'resume\' before \'invoke\' with coroutine"

    .line 52
    .line 53
    invoke-direct {p0, p1}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 54
    .line 55
    .line 56
    throw p0

    .line 57
    :cond_2
    iget-object p1, v0, Ladz;->f:Lafp;

    .line 58
    .line 59
    invoke-static {p2}, Lacsp;->P(Ljava/lang/Object;)V

    .line 60
    .line 61
    .line 62
    goto :goto_1

    .line 63
    :cond_3
    invoke-static {p2}, Lacsp;->P(Ljava/lang/Object;)V

    .line 64
    .line 65
    .line 66
    iget-object p2, p0, Laee;->g:Ljava/util/List;

    .line 67
    .line 68
    iput-object p1, v0, Ladz;->f:Lafp;

    .line 69
    .line 70
    iput v4, v0, Ladz;->e:I

    .line 71
    .line 72
    invoke-direct {p0, p2}, Laee;->i(Ljava/util/List;)Ljava/lang/Object;

    .line 73
    .line 74
    .line 75
    move-result-object p2

    .line 76
    if-eq p2, v1, :cond_6

    .line 77
    .line 78
    :goto_1
    iget-object p2, p0, Laee;->f:Ljava/util/Set;

    .line 79
    .line 80
    invoke-interface {p2}, Ljava/util/Set;->iterator()Ljava/util/Iterator;

    .line 81
    .line 82
    .line 83
    move-result-object v2

    .line 84
    :goto_2
    invoke-interface {v2}, Ljava/util/Iterator;->hasNext()Z

    .line 85
    .line 86
    .line 87
    move-result v4

    .line 88
    if-eqz v4, :cond_4

    .line 89
    .line 90
    invoke-interface {v2}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 91
    .line 92
    .line 93
    move-result-object v4

    .line 94
    check-cast v4, Labn;

    .line 95
    .line 96
    invoke-virtual {v4}, Labn;->d()V

    .line 97
    .line 98
    .line 99
    goto :goto_2

    .line 100
    :cond_4
    invoke-interface {p2}, Ljava/util/Set;->iterator()Ljava/util/Iterator;

    .line 101
    .line 102
    .line 103
    move-result-object p2

    .line 104
    move-object v2, p1

    .line 105
    move-object p1, p2

    .line 106
    :goto_3
    invoke-interface {p1}, Ljava/util/Iterator;->hasNext()Z

    .line 107
    .line 108
    .line 109
    move-result p2

    .line 110
    if-eqz p2, :cond_5

    .line 111
    .line 112
    invoke-interface {p1}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 113
    .line 114
    .line 115
    move-result-object p2

    .line 116
    check-cast p2, Labn;

    .line 117
    .line 118
    iput-object v2, v0, Ladz;->f:Lafp;

    .line 119
    .line 120
    iput-object p1, v0, Ladz;->a:Ljava/lang/Object;

    .line 121
    .line 122
    const/4 v4, 0x0

    .line 123
    iput-object v4, v0, Ladz;->b:Ljava/lang/Object;

    .line 124
    .line 125
    iput v3, v0, Ladz;->e:I

    .line 126
    .line 127
    invoke-virtual {p2, v0}, Labn;->b(Lacvx;)Ljava/lang/Object;

    .line 128
    .line 129
    .line 130
    move-result-object p2

    .line 131
    if-eq p2, v1, :cond_6

    .line 132
    .line 133
    goto :goto_3

    .line 134
    :cond_5
    iget-object p0, p0, Laee;->f:Ljava/util/Set;

    .line 135
    .line 136
    invoke-interface {p0}, Ljava/util/Set;->clear()V

    .line 137
    .line 138
    .line 139
    iget-object p0, v2, Lafp;->a:Ladby;

    .line 140
    .line 141
    sget-object v1, Lactx;->a:Lactx;

    .line 142
    .line 143
    invoke-virtual {p0, v1}, Ladef;->S(Ljava/lang/Object;)Z

    .line 144
    .line 145
    .line 146
    :cond_6
    return-object v1
.end method

.method public final e(Lafq;Lacvx;)Ljava/lang/Object;
    .locals 8

    .line 1
    instance-of v0, p2, Laea;

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    move-object v0, p2

    .line 6
    check-cast v0, Laea;

    .line 7
    .line 8
    iget v1, v0, Laea;->d:I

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
    iput v1, v0, Laea;->d:I

    .line 18
    .line 19
    goto :goto_0

    .line 20
    :cond_0
    new-instance v0, Laea;

    .line 21
    .line 22
    invoke-direct {v0, p0, p2}, Laea;-><init>(Laee;Lacvx;)V

    .line 23
    .line 24
    .line 25
    :goto_0
    iget-object p2, v0, Laea;->b:Ljava/lang/Object;

    .line 26
    .line 27
    sget-object v1, Lacwf;->a:Lacwf;

    .line 28
    .line 29
    iget v2, v0, Laea;->d:I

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
    iget-object p0, v0, Laea;->a:Ljava/lang/Object;

    .line 40
    .line 41
    iget-object p0, v0, Laea;->f:Ljava/lang/String;

    .line 42
    .line 43
    iget-object p0, v0, Laea;->e:Lafq;

    .line 44
    .line 45
    invoke-static {p2}, Lacsp;->P(Ljava/lang/Object;)V

    .line 46
    .line 47
    .line 48
    goto/16 :goto_4

    .line 49
    .line 50
    :cond_1
    new-instance p0, Ljava/lang/IllegalStateException;

    .line 51
    .line 52
    const-string p1, "call to \'resume\' before \'invoke\' with coroutine"

    .line 53
    .line 54
    invoke-direct {p0, p1}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 55
    .line 56
    .line 57
    throw p0

    .line 58
    :cond_2
    iget-object p1, v0, Laea;->f:Ljava/lang/String;

    .line 59
    .line 60
    iget-object v2, v0, Laea;->e:Lafq;

    .line 61
    .line 62
    invoke-static {p2}, Lacsp;->P(Ljava/lang/Object;)V

    .line 63
    .line 64
    .line 65
    goto :goto_2

    .line 66
    :cond_3
    invoke-static {p2}, Lacsp;->P(Ljava/lang/Object;)V

    .line 67
    .line 68
    .line 69
    iget-object p2, p1, Lafq;->a:Ljava/lang/String;

    .line 70
    .line 71
    invoke-static {p2}, Laju;->a(Ljava/lang/String;)Ljava/lang/String;

    .line 72
    .line 73
    .line 74
    move-result-object v2

    .line 75
    new-instance v5, Ljava/lang/StringBuilder;

    .line 76
    .line 77
    const-string v6, "Camera2DeviceManagerImpl#processRequestCloseById("

    .line 78
    .line 79
    invoke-direct {v5, v6}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    .line 80
    .line 81
    .line 82
    invoke-virtual {v5, v2}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 83
    .line 84
    .line 85
    const/16 v2, 0x29

    .line 86
    .line 87
    invoke-virtual {v5, v2}, Ljava/lang/StringBuilder;->append(C)Ljava/lang/StringBuilder;

    .line 88
    .line 89
    .line 90
    invoke-virtual {v5}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 91
    .line 92
    .line 93
    move-result-object v2

    .line 94
    const-string v5, "CXCP"

    .line 95
    .line 96
    invoke-static {v5, v2}, Landroid/util/Log;->i(Ljava/lang/String;Ljava/lang/String;)I

    .line 97
    .line 98
    .line 99
    iget-object v2, p0, Laee;->g:Ljava/util/List;

    .line 100
    .line 101
    new-instance v5, Ljava/util/ArrayList;

    .line 102
    .line 103
    invoke-direct {v5}, Ljava/util/ArrayList;-><init>()V

    .line 104
    .line 105
    .line 106
    invoke-interface {v2}, Ljava/lang/Iterable;->iterator()Ljava/util/Iterator;

    .line 107
    .line 108
    .line 109
    move-result-object v2

    .line 110
    :goto_1
    invoke-interface {v2}, Ljava/util/Iterator;->hasNext()Z

    .line 111
    .line 112
    .line 113
    move-result v6

    .line 114
    if-eqz v6, :cond_5

    .line 115
    .line 116
    invoke-interface {v2}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 117
    .line 118
    .line 119
    move-result-object v6

    .line 120
    move-object v7, v6

    .line 121
    check-cast v7, Laxn;

    .line 122
    .line 123
    iget-object v7, v7, Laxn;->c:Ljava/lang/Object;

    .line 124
    .line 125
    check-cast v7, Lafr;

    .line 126
    .line 127
    iget-object v7, v7, Lafr;->a:Laga;

    .line 128
    .line 129
    iget-object v7, v7, Laga;->a:Ljava/lang/String;

    .line 130
    .line 131
    invoke-static {v7, p2}, Lacyo;->k(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 132
    .line 133
    .line 134
    move-result v7

    .line 135
    if-eqz v7, :cond_4

    .line 136
    .line 137
    invoke-interface {v5, v6}, Ljava/util/Collection;->add(Ljava/lang/Object;)Z

    .line 138
    .line 139
    .line 140
    :cond_4
    goto :goto_1

    .line 141
    :cond_5
    iput-object p1, v0, Laea;->e:Lafq;

    .line 142
    .line 143
    iput-object p2, v0, Laea;->f:Ljava/lang/String;

    .line 144
    .line 145
    iput v4, v0, Laea;->d:I

    .line 146
    .line 147
    invoke-direct {p0, v5}, Laee;->i(Ljava/util/List;)Ljava/lang/Object;

    .line 148
    .line 149
    .line 150
    move-result-object v2

    .line 151
    if-eq v2, v1, :cond_9

    .line 152
    .line 153
    move-object v2, p1

    .line 154
    move-object p1, p2

    .line 155
    :goto_2
    iget-object p0, p0, Laee;->f:Ljava/util/Set;

    .line 156
    .line 157
    invoke-interface {p0}, Ljava/lang/Iterable;->iterator()Ljava/util/Iterator;

    .line 158
    .line 159
    .line 160
    move-result-object p2

    .line 161
    :goto_3
    invoke-interface {p2}, Ljava/util/Iterator;->hasNext()Z

    .line 162
    .line 163
    .line 164
    move-result v4

    .line 165
    const/4 v5, 0x0

    .line 166
    if-eqz v4, :cond_6

    .line 167
    .line 168
    invoke-interface {p2}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 169
    .line 170
    .line 171
    move-result-object v4

    .line 172
    move-object v6, v4

    .line 173
    check-cast v6, Labn;

    .line 174
    .line 175
    invoke-virtual {v6}, Labn;->c()Ljava/lang/String;

    .line 176
    .line 177
    .line 178
    move-result-object v6

    .line 179
    invoke-static {v6, p1}, Lacyo;->k(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 180
    .line 181
    .line 182
    move-result v6

    .line 183
    if-nez v6, :cond_7

    .line 184
    .line 185
    goto :goto_3

    .line 186
    :cond_6
    move-object v4, v5

    .line 187
    :cond_7
    check-cast v4, Labn;

    .line 188
    .line 189
    if-eqz v4, :cond_8

    .line 190
    .line 191
    invoke-interface {p0, v4}, Ljava/util/Set;->remove(Ljava/lang/Object;)Z

    .line 192
    .line 193
    .line 194
    invoke-virtual {v4}, Labn;->d()V

    .line 195
    .line 196
    .line 197
    iput-object v2, v0, Laea;->e:Lafq;

    .line 198
    .line 199
    iput-object v5, v0, Laea;->f:Ljava/lang/String;

    .line 200
    .line 201
    iput-object v5, v0, Laea;->a:Ljava/lang/Object;

    .line 202
    .line 203
    iput v3, v0, Laea;->d:I

    .line 204
    .line 205
    invoke-virtual {v4, v0}, Labn;->b(Lacvx;)Ljava/lang/Object;

    .line 206
    .line 207
    .line 208
    move-result-object p0

    .line 209
    if-eq p0, v1, :cond_9

    .line 210
    .line 211
    :cond_8
    move-object p0, v2

    .line 212
    :goto_4
    sget-object v1, Lactx;->a:Lactx;

    .line 213
    .line 214
    iget-object p0, p0, Lafq;->b:Ladby;

    .line 215
    .line 216
    invoke-virtual {p0, v1}, Ladef;->S(Ljava/lang/Object;)Z

    .line 217
    .line 218
    .line 219
    :cond_9
    return-object v1
.end method

.method public final f(Lafr;Ladco;Lacvx;)Ljava/lang/Object;
    .locals 9

    .line 1
    instance-of v0, p3, Laeb;

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    move-object v0, p3

    .line 6
    check-cast v0, Laeb;

    .line 7
    .line 8
    iget v1, v0, Laeb;->h:I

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
    iput v1, v0, Laeb;->h:I

    .line 18
    .line 19
    goto :goto_0

    .line 20
    :cond_0
    new-instance v0, Laeb;

    .line 21
    .line 22
    invoke-direct {v0, p0, p3}, Laeb;-><init>(Laee;Lacvx;)V

    .line 23
    .line 24
    .line 25
    :goto_0
    iget-object p3, v0, Laeb;->f:Ljava/lang/Object;

    .line 26
    .line 27
    sget-object v1, Lacwf;->a:Lacwf;

    .line 28
    .line 29
    iget v2, v0, Laeb;->h:I

    .line 30
    .line 31
    const/4 v3, 0x0

    .line 32
    packed-switch v2, :pswitch_data_0

    .line 33
    .line 34
    .line 35
    new-instance p0, Ljava/lang/IllegalStateException;

    .line 36
    .line 37
    const-string p1, "call to \'resume\' before \'invoke\' with coroutine"

    .line 38
    .line 39
    invoke-direct {p0, p1}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 40
    .line 41
    .line 42
    throw p0

    .line 43
    :pswitch_0
    iget-object p0, v0, Laeb;->e:Ljava/lang/Object;

    .line 44
    .line 45
    iget-object p0, v0, Laeb;->d:Ljava/lang/Object;

    .line 46
    .line 47
    iget-object p0, v0, Laeb;->c:Ljava/lang/Object;

    .line 48
    .line 49
    check-cast p0, Ladv;

    .line 50
    .line 51
    iget-object p0, v0, Laeb;->b:Ljava/lang/Object;

    .line 52
    .line 53
    iget-object p0, v0, Laeb;->j:Ljava/lang/String;

    .line 54
    .line 55
    iget-object p0, v0, Laeb;->a:Ljava/lang/Object;

    .line 56
    .line 57
    iget-object p0, v0, Laeb;->i:Lafr;

    .line 58
    .line 59
    invoke-static {p3}, Lacsp;->P(Ljava/lang/Object;)V

    .line 60
    .line 61
    .line 62
    goto/16 :goto_c

    .line 63
    .line 64
    :pswitch_1
    iget-object p1, v0, Laeb;->e:Ljava/lang/Object;

    .line 65
    .line 66
    iget-object p1, v0, Laeb;->d:Ljava/lang/Object;

    .line 67
    .line 68
    iget-object p1, v0, Laeb;->c:Ljava/lang/Object;

    .line 69
    .line 70
    check-cast p1, Ladv;

    .line 71
    .line 72
    iget-object p1, v0, Laeb;->b:Ljava/lang/Object;

    .line 73
    .line 74
    iget-object p1, v0, Laeb;->j:Ljava/lang/String;

    .line 75
    .line 76
    iget-object p1, v0, Laeb;->a:Ljava/lang/Object;

    .line 77
    .line 78
    iget-object p1, v0, Laeb;->i:Lafr;

    .line 79
    .line 80
    invoke-static {p3}, Lacsp;->P(Ljava/lang/Object;)V

    .line 81
    .line 82
    .line 83
    goto/16 :goto_b

    .line 84
    .line 85
    :pswitch_2
    iget-object p1, v0, Laeb;->b:Ljava/lang/Object;

    .line 86
    .line 87
    iget-object p1, v0, Laeb;->j:Ljava/lang/String;

    .line 88
    .line 89
    iget-object p2, v0, Laeb;->a:Ljava/lang/Object;

    .line 90
    .line 91
    iget-object p2, v0, Laeb;->i:Lafr;

    .line 92
    .line 93
    invoke-static {p3}, Lacsp;->P(Ljava/lang/Object;)V

    .line 94
    .line 95
    .line 96
    move-object v8, p2

    .line 97
    move-object p2, p1

    .line 98
    move-object p1, v8

    .line 99
    goto/16 :goto_8

    .line 100
    .line 101
    :pswitch_3
    iget-object p1, v0, Laeb;->d:Ljava/lang/Object;

    .line 102
    .line 103
    iget-object p1, v0, Laeb;->c:Ljava/lang/Object;

    .line 104
    .line 105
    iget-object p2, v0, Laeb;->b:Ljava/lang/Object;

    .line 106
    .line 107
    iget-object p2, v0, Laeb;->j:Ljava/lang/String;

    .line 108
    .line 109
    iget-object v2, v0, Laeb;->a:Ljava/lang/Object;

    .line 110
    .line 111
    iget-object v4, v0, Laeb;->i:Lafr;

    .line 112
    .line 113
    invoke-static {p3}, Lacsp;->P(Ljava/lang/Object;)V

    .line 114
    .line 115
    .line 116
    goto/16 :goto_6

    .line 117
    .line 118
    :pswitch_4
    iget-object p1, v0, Laeb;->b:Ljava/lang/Object;

    .line 119
    .line 120
    iget-object p2, v0, Laeb;->j:Ljava/lang/String;

    .line 121
    .line 122
    iget-object v2, v0, Laeb;->a:Ljava/lang/Object;

    .line 123
    .line 124
    iget-object v4, v0, Laeb;->i:Lafr;

    .line 125
    .line 126
    invoke-static {p3}, Lacsp;->P(Ljava/lang/Object;)V

    .line 127
    .line 128
    .line 129
    goto/16 :goto_4

    .line 130
    .line 131
    :pswitch_5
    invoke-static {p3}, Lacsp;->P(Ljava/lang/Object;)V

    .line 132
    .line 133
    .line 134
    iget-object p3, p1, Lafr;->a:Laga;

    .line 135
    .line 136
    iget-object p3, p3, Laga;->a:Ljava/lang/String;

    .line 137
    .line 138
    iget-object v2, p1, Lafr;->b:Ljava/util/List;

    .line 139
    .line 140
    invoke-interface {v2}, Ljava/util/List;->isEmpty()Z

    .line 141
    .line 142
    .line 143
    move-result v4

    .line 144
    if-eqz v4, :cond_2

    .line 145
    .line 146
    iget-object v2, p0, Laee;->f:Ljava/util/Set;

    .line 147
    .line 148
    new-instance v4, Ljava/util/ArrayList;

    .line 149
    .line 150
    invoke-direct {v4}, Ljava/util/ArrayList;-><init>()V

    .line 151
    .line 152
    .line 153
    invoke-interface {v2}, Ljava/lang/Iterable;->iterator()Ljava/util/Iterator;

    .line 154
    .line 155
    .line 156
    move-result-object v2

    .line 157
    :goto_1
    invoke-interface {v2}, Ljava/util/Iterator;->hasNext()Z

    .line 158
    .line 159
    .line 160
    move-result v5

    .line 161
    if-eqz v5, :cond_5

    .line 162
    .line 163
    invoke-interface {v2}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 164
    .line 165
    .line 166
    move-result-object v5

    .line 167
    move-object v6, v5

    .line 168
    check-cast v6, Labn;

    .line 169
    .line 170
    invoke-virtual {v6}, Labn;->c()Ljava/lang/String;

    .line 171
    .line 172
    .line 173
    move-result-object v6

    .line 174
    invoke-static {v6, p3}, Lacyo;->k(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 175
    .line 176
    .line 177
    move-result v6

    .line 178
    if-nez v6, :cond_1

    .line 179
    .line 180
    invoke-interface {v4, v5}, Ljava/util/Collection;->add(Ljava/lang/Object;)Z

    .line 181
    .line 182
    .line 183
    :cond_1
    goto :goto_1

    .line 184
    :cond_2
    new-instance v4, Laju;

    .line 185
    .line 186
    invoke-direct {v4, p3}, Laju;-><init>(Ljava/lang/String;)V

    .line 187
    .line 188
    .line 189
    invoke-static {v2, v4}, Lzws;->aX(Ljava/util/Collection;Ljava/lang/Object;)Ljava/util/List;

    .line 190
    .line 191
    .line 192
    move-result-object v2

    .line 193
    invoke-static {v2}, Lzws;->bj(Ljava/lang/Iterable;)Ljava/util/Set;

    .line 194
    .line 195
    .line 196
    move-result-object v2

    .line 197
    iget-object v4, p0, Laee;->f:Ljava/util/Set;

    .line 198
    .line 199
    new-instance v5, Ljava/util/ArrayList;

    .line 200
    .line 201
    invoke-direct {v5}, Ljava/util/ArrayList;-><init>()V

    .line 202
    .line 203
    .line 204
    invoke-interface {v4}, Ljava/lang/Iterable;->iterator()Ljava/util/Iterator;

    .line 205
    .line 206
    .line 207
    move-result-object v4

    .line 208
    :goto_2
    invoke-interface {v4}, Ljava/util/Iterator;->hasNext()Z

    .line 209
    .line 210
    .line 211
    move-result v6

    .line 212
    if-eqz v6, :cond_4

    .line 213
    .line 214
    invoke-interface {v4}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 215
    .line 216
    .line 217
    move-result-object v6

    .line 218
    move-object v7, v6

    .line 219
    check-cast v7, Labn;

    .line 220
    .line 221
    iget-object v7, v7, Labn;->b:Ljava/util/Set;

    .line 222
    .line 223
    invoke-static {v7, v2}, Lacyo;->k(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 224
    .line 225
    .line 226
    move-result v7

    .line 227
    if-nez v7, :cond_3

    .line 228
    .line 229
    invoke-interface {v5, v6}, Ljava/util/Collection;->add(Ljava/lang/Object;)Z

    .line 230
    .line 231
    .line 232
    :cond_3
    goto :goto_2

    .line 233
    :cond_4
    move-object v4, v5

    .line 234
    :cond_5
    invoke-interface {v4}, Ljava/util/Collection;->isEmpty()Z

    .line 235
    .line 236
    .line 237
    move-result v2

    .line 238
    if-nez v2, :cond_9

    .line 239
    .line 240
    iget-object v2, p0, Laee;->f:Ljava/util/Set;

    .line 241
    .line 242
    invoke-interface {v2, v4}, Ljava/util/Set;->removeAll(Ljava/util/Collection;)Z

    .line 243
    .line 244
    .line 245
    iget-object v2, p0, Laee;->g:Ljava/util/List;

    .line 246
    .line 247
    new-instance v5, Ljava/util/ArrayList;

    .line 248
    .line 249
    invoke-direct {v5}, Ljava/util/ArrayList;-><init>()V

    .line 250
    .line 251
    .line 252
    invoke-interface {v2}, Ljava/lang/Iterable;->iterator()Ljava/util/Iterator;

    .line 253
    .line 254
    .line 255
    move-result-object v2

    .line 256
    :goto_3
    invoke-interface {v2}, Ljava/util/Iterator;->hasNext()Z

    .line 257
    .line 258
    .line 259
    move-result v6

    .line 260
    if-eqz v6, :cond_7

    .line 261
    .line 262
    invoke-interface {v2}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 263
    .line 264
    .line 265
    move-result-object v6

    .line 266
    move-object v7, v6

    .line 267
    check-cast v7, Laxn;

    .line 268
    .line 269
    iget-object v7, v7, Laxn;->a:Ljava/lang/Object;

    .line 270
    .line 271
    invoke-interface {v4, v7}, Ljava/util/List;->contains(Ljava/lang/Object;)Z

    .line 272
    .line 273
    .line 274
    move-result v7

    .line 275
    if-eqz v7, :cond_6

    .line 276
    .line 277
    invoke-interface {v5, v6}, Ljava/util/Collection;->add(Ljava/lang/Object;)Z

    .line 278
    .line 279
    .line 280
    :cond_6
    goto :goto_3

    .line 281
    :cond_7
    iput-object p1, v0, Laeb;->i:Lafr;

    .line 282
    .line 283
    iput-object p2, v0, Laeb;->a:Ljava/lang/Object;

    .line 284
    .line 285
    iput-object p3, v0, Laeb;->j:Ljava/lang/String;

    .line 286
    .line 287
    iput-object v4, v0, Laeb;->b:Ljava/lang/Object;

    .line 288
    .line 289
    const/4 v2, 0x1

    .line 290
    iput v2, v0, Laeb;->h:I

    .line 291
    .line 292
    invoke-direct {p0, v5}, Laee;->i(Ljava/util/List;)Ljava/lang/Object;

    .line 293
    .line 294
    .line 295
    move-result-object v2

    .line 296
    if-eq v2, v1, :cond_15

    .line 297
    .line 298
    move-object v2, v4

    .line 299
    move-object v4, p1

    .line 300
    move-object p1, v2

    .line 301
    move-object v2, p2

    .line 302
    move-object p2, p3

    .line 303
    :goto_4
    invoke-interface {p1}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 304
    .line 305
    .line 306
    move-result-object p3

    .line 307
    :goto_5
    invoke-interface {p3}, Ljava/util/Iterator;->hasNext()Z

    .line 308
    .line 309
    .line 310
    move-result v5

    .line 311
    if-eqz v5, :cond_8

    .line 312
    .line 313
    invoke-interface {p3}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 314
    .line 315
    .line 316
    move-result-object v5

    .line 317
    check-cast v5, Labn;

    .line 318
    .line 319
    invoke-virtual {v5}, Labn;->d()V

    .line 320
    .line 321
    .line 322
    goto :goto_5

    .line 323
    :cond_8
    invoke-interface {p1}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 324
    .line 325
    .line 326
    move-result-object p1

    .line 327
    :goto_6
    move-object p3, p2

    .line 328
    move-object p2, v2

    .line 329
    :goto_7
    invoke-interface {p1}, Ljava/util/Iterator;->hasNext()Z

    .line 330
    .line 331
    .line 332
    move-result v2

    .line 333
    if-eqz v2, :cond_a

    .line 334
    .line 335
    invoke-interface {p1}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 336
    .line 337
    .line 338
    move-result-object v2

    .line 339
    check-cast v2, Labn;

    .line 340
    .line 341
    iput-object v4, v0, Laeb;->i:Lafr;

    .line 342
    .line 343
    iput-object p2, v0, Laeb;->a:Ljava/lang/Object;

    .line 344
    .line 345
    iput-object p3, v0, Laeb;->j:Ljava/lang/String;

    .line 346
    .line 347
    iput-object v3, v0, Laeb;->b:Ljava/lang/Object;

    .line 348
    .line 349
    iput-object p1, v0, Laeb;->c:Ljava/lang/Object;

    .line 350
    .line 351
    iput-object v3, v0, Laeb;->d:Ljava/lang/Object;

    .line 352
    .line 353
    const/4 v5, 0x2

    .line 354
    iput v5, v0, Laeb;->h:I

    .line 355
    .line 356
    invoke-virtual {v2, v0}, Labn;->b(Lacvx;)Ljava/lang/Object;

    .line 357
    .line 358
    .line 359
    move-result-object v2

    .line 360
    if-eq v2, v1, :cond_15

    .line 361
    .line 362
    goto :goto_7

    .line 363
    :cond_9
    move-object v4, p1

    .line 364
    :cond_a
    move-object p1, p3

    .line 365
    const-string p3, "cameraId"

    .line 366
    .line 367
    invoke-static {p1, p3}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 368
    .line 369
    .line 370
    iget-object p3, v4, Lafr;->a:Laga;

    .line 371
    .line 372
    iget-object v2, p0, Laee;->i:Laxn;

    .line 373
    .line 374
    iget-object v5, v2, Laxn;->b:Ljava/lang/Object;

    .line 375
    .line 376
    monitor-enter v5

    .line 377
    :try_start_0
    iget-object v2, v2, Laxn;->a:Ljava/lang/Object;

    .line 378
    .line 379
    new-instance v6, Laju;

    .line 380
    .line 381
    invoke-direct {v6, p1}, Laju;-><init>(Ljava/lang/String;)V

    .line 382
    .line 383
    .line 384
    invoke-interface {v2, v6, p3}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 385
    .line 386
    .line 387
    monitor-exit v5

    .line 388
    iput-object v4, v0, Laeb;->i:Lafr;

    .line 389
    .line 390
    iput-object v3, v0, Laeb;->a:Ljava/lang/Object;

    .line 391
    .line 392
    iput-object p1, v0, Laeb;->j:Ljava/lang/String;

    .line 393
    .line 394
    iput-object v3, v0, Laeb;->b:Ljava/lang/Object;

    .line 395
    .line 396
    iput-object v3, v0, Laeb;->c:Ljava/lang/Object;

    .line 397
    .line 398
    iput-object v3, v0, Laeb;->d:Ljava/lang/Object;

    .line 399
    .line 400
    const/4 p3, 0x3

    .line 401
    iput p3, v0, Laeb;->h:I

    .line 402
    .line 403
    invoke-virtual {p0, p1, v4, p2, v0}, Laee;->g(Ljava/lang/String;Lafr;Ladco;Lacvx;)Ljava/lang/Object;

    .line 404
    .line 405
    .line 406
    move-result-object p3

    .line 407
    if-eq p3, v1, :cond_15

    .line 408
    .line 409
    move-object p2, p1

    .line 410
    move-object p1, v4

    .line 411
    :goto_8
    check-cast p3, Ladv;

    .line 412
    .line 413
    instance-of v2, p3, Ladt;

    .line 414
    .line 415
    if-eqz v2, :cond_c

    .line 416
    .line 417
    check-cast p3, Ladt;

    .line 418
    .line 419
    iget-object p0, p3, Ladt;->a:Lza;

    .line 420
    .line 421
    if-eqz p0, :cond_b

    .line 422
    .line 423
    iget p0, p0, Lza;->a:I

    .line 424
    .line 425
    const/16 p1, 0xd

    .line 426
    .line 427
    invoke-static {p0, p1}, Lrfl;->T(II)Z

    .line 428
    .line 429
    .line 430
    move-result p1

    .line 431
    if-nez p1, :cond_b

    .line 432
    .line 433
    invoke-static {p2}, Laju;->a(Ljava/lang/String;)Ljava/lang/String;

    .line 434
    .line 435
    .line 436
    move-result-object p1

    .line 437
    invoke-static {p0}, Lza;->a(I)Ljava/lang/String;

    .line 438
    .line 439
    .line 440
    move-result-object p0

    .line 441
    new-instance p2, Ljava/lang/StringBuilder;

    .line 442
    .line 443
    const-string p3, "Failed to retrieve active camera for "

    .line 444
    .line 445
    invoke-direct {p2, p3}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    .line 446
    .line 447
    .line 448
    invoke-virtual {p2, p1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 449
    .line 450
    .line 451
    const-string p1, ". Last camera error was "

    .line 452
    .line 453
    invoke-virtual {p2, p1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 454
    .line 455
    .line 456
    invoke-virtual {p2, p0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 457
    .line 458
    .line 459
    invoke-virtual {p2}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 460
    .line 461
    .line 462
    move-result-object p0

    .line 463
    const-string p1, "CXCP"

    .line 464
    .line 465
    invoke-static {p1, p0}, Landroid/util/Log;->e(Ljava/lang/String;Ljava/lang/String;)I

    .line 466
    .line 467
    .line 468
    goto/16 :goto_c

    .line 469
    .line 470
    :cond_b
    invoke-static {p2}, Laju;->a(Ljava/lang/String;)Ljava/lang/String;

    .line 471
    .line 472
    .line 473
    move-result-object p0

    .line 474
    new-instance p1, Ljava/lang/StringBuilder;

    .line 475
    .line 476
    const-string p2, "Failed to retrieve active camera for "

    .line 477
    .line 478
    invoke-direct {p1, p2}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    .line 479
    .line 480
    .line 481
    invoke-virtual {p1, p0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 482
    .line 483
    .line 484
    const-string p0, ". Camera might have been aborted or closed during opening."

    .line 485
    .line 486
    invoke-virtual {p1, p0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 487
    .line 488
    .line 489
    invoke-virtual {p1}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 490
    .line 491
    .line 492
    move-result-object p0

    .line 493
    const-string p1, "CXCP"

    .line 494
    .line 495
    invoke-static {p1, p0}, Landroid/util/Log;->w(Ljava/lang/String;Ljava/lang/String;)I

    .line 496
    .line 497
    .line 498
    goto/16 :goto_c

    .line 499
    .line 500
    :cond_c
    instance-of p2, p3, Ladu;

    .line 501
    .line 502
    if-eqz p2, :cond_14

    .line 503
    .line 504
    check-cast p3, Ladu;

    .line 505
    .line 506
    iget-object p2, p3, Ladu;->a:Labn;

    .line 507
    .line 508
    iget-object p3, p3, Ladu;->b:Lagy;

    .line 509
    .line 510
    iget-object v2, p1, Lafr;->b:Ljava/util/List;

    .line 511
    .line 512
    invoke-interface {v2}, Ljava/util/Collection;->isEmpty()Z

    .line 513
    .line 514
    .line 515
    move-result v4

    .line 516
    if-nez v4, :cond_12

    .line 517
    .line 518
    instance-of v4, v2, Ljava/util/Collection;

    .line 519
    .line 520
    if-eqz v4, :cond_d

    .line 521
    .line 522
    invoke-interface {v2}, Ljava/util/Collection;->isEmpty()Z

    .line 523
    .line 524
    .line 525
    move-result v4

    .line 526
    if-nez v4, :cond_11

    .line 527
    .line 528
    :cond_d
    invoke-interface {v2}, Ljava/lang/Iterable;->iterator()Ljava/util/Iterator;

    .line 529
    .line 530
    .line 531
    move-result-object v2

    .line 532
    :goto_9
    invoke-interface {v2}, Ljava/util/Iterator;->hasNext()Z

    .line 533
    .line 534
    .line 535
    move-result v4

    .line 536
    if-eqz v4, :cond_11

    .line 537
    .line 538
    invoke-interface {v2}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 539
    .line 540
    .line 541
    move-result-object v4

    .line 542
    check-cast v4, Laju;

    .line 543
    .line 544
    iget-object v4, v4, Laju;->a:Ljava/lang/String;

    .line 545
    .line 546
    iget-object v5, p0, Laee;->g:Ljava/util/List;

    .line 547
    .line 548
    instance-of v6, v5, Ljava/util/Collection;

    .line 549
    .line 550
    if-eqz v6, :cond_e

    .line 551
    .line 552
    invoke-interface {v5}, Ljava/util/Collection;->isEmpty()Z

    .line 553
    .line 554
    .line 555
    move-result v6

    .line 556
    if-nez v6, :cond_10

    .line 557
    .line 558
    :cond_e
    invoke-interface {v5}, Ljava/lang/Iterable;->iterator()Ljava/util/Iterator;

    .line 559
    .line 560
    .line 561
    move-result-object v6

    .line 562
    :goto_a
    invoke-interface {v6}, Ljava/util/Iterator;->hasNext()Z

    .line 563
    .line 564
    .line 565
    move-result v7

    .line 566
    if-eqz v7, :cond_10

    .line 567
    .line 568
    invoke-interface {v6}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 569
    .line 570
    .line 571
    move-result-object v7

    .line 572
    check-cast v7, Laxn;

    .line 573
    .line 574
    iget-object v7, v7, Laxn;->a:Ljava/lang/Object;

    .line 575
    .line 576
    check-cast v7, Labn;

    .line 577
    .line 578
    invoke-virtual {v7}, Labn;->c()Ljava/lang/String;

    .line 579
    .line 580
    .line 581
    move-result-object v7

    .line 582
    invoke-static {v7, v4}, Lacyo;->k(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 583
    .line 584
    .line 585
    move-result v7

    .line 586
    if-eqz v7, :cond_f

    .line 587
    .line 588
    goto :goto_9

    .line 589
    :cond_f
    goto :goto_a

    .line 590
    :cond_10
    new-instance p0, Laxn;

    .line 591
    .line 592
    invoke-direct {p0, p1, p2, p3}, Laxn;-><init>(Lafr;Labn;Lagy;)V

    .line 593
    .line 594
    .line 595
    invoke-interface {v5, p0}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 596
    .line 597
    .line 598
    sget-object v1, Lactx;->a:Lactx;

    .line 599
    .line 600
    goto :goto_d

    .line 601
    :cond_11
    iget-object v2, p1, Lafr;->a:Laga;

    .line 602
    .line 603
    iput-object p1, v0, Laeb;->i:Lafr;

    .line 604
    .line 605
    iput-object v3, v0, Laeb;->a:Ljava/lang/Object;

    .line 606
    .line 607
    iput-object v3, v0, Laeb;->j:Ljava/lang/String;

    .line 608
    .line 609
    iput-object v3, v0, Laeb;->b:Ljava/lang/Object;

    .line 610
    .line 611
    iput-object v3, v0, Laeb;->c:Ljava/lang/Object;

    .line 612
    .line 613
    iput-object v3, v0, Laeb;->d:Ljava/lang/Object;

    .line 614
    .line 615
    iput-object v3, v0, Laeb;->e:Ljava/lang/Object;

    .line 616
    .line 617
    const/4 v4, 0x4

    .line 618
    iput v4, v0, Laeb;->h:I

    .line 619
    .line 620
    invoke-virtual {p2, v2, p3}, Labn;->e(Laga;Lagy;)Ljava/lang/Object;

    .line 621
    .line 622
    .line 623
    move-result-object p2

    .line 624
    if-eq p2, v1, :cond_15

    .line 625
    .line 626
    :goto_b
    iget-object p1, p1, Lafr;->b:Ljava/util/List;

    .line 627
    .line 628
    invoke-static {p1}, Lzws;->bj(Ljava/lang/Iterable;)Ljava/util/Set;

    .line 629
    .line 630
    .line 631
    move-result-object p1

    .line 632
    iput-object v3, v0, Laeb;->i:Lafr;

    .line 633
    .line 634
    iput-object v3, v0, Laeb;->a:Ljava/lang/Object;

    .line 635
    .line 636
    iput-object v3, v0, Laeb;->j:Ljava/lang/String;

    .line 637
    .line 638
    iput-object v3, v0, Laeb;->b:Ljava/lang/Object;

    .line 639
    .line 640
    iput-object v3, v0, Laeb;->c:Ljava/lang/Object;

    .line 641
    .line 642
    iput-object v3, v0, Laeb;->d:Ljava/lang/Object;

    .line 643
    .line 644
    iput-object v3, v0, Laeb;->e:Ljava/lang/Object;

    .line 645
    .line 646
    const/4 p2, 0x5

    .line 647
    iput p2, v0, Laeb;->h:I

    .line 648
    .line 649
    invoke-virtual {p0, p1, v0}, Laee;->a(Ljava/util/Set;Lacvx;)Ljava/lang/Object;

    .line 650
    .line 651
    .line 652
    move-result-object p0

    .line 653
    if-ne p0, v1, :cond_13

    .line 654
    .line 655
    goto :goto_d

    .line 656
    :cond_12
    iget-object p0, p1, Lafr;->a:Laga;

    .line 657
    .line 658
    iput-object v3, v0, Laeb;->i:Lafr;

    .line 659
    .line 660
    iput-object v3, v0, Laeb;->a:Ljava/lang/Object;

    .line 661
    .line 662
    iput-object v3, v0, Laeb;->j:Ljava/lang/String;

    .line 663
    .line 664
    iput-object v3, v0, Laeb;->b:Ljava/lang/Object;

    .line 665
    .line 666
    iput-object v3, v0, Laeb;->c:Ljava/lang/Object;

    .line 667
    .line 668
    iput-object v3, v0, Laeb;->d:Ljava/lang/Object;

    .line 669
    .line 670
    iput-object v3, v0, Laeb;->e:Ljava/lang/Object;

    .line 671
    .line 672
    const/4 p1, 0x6

    .line 673
    iput p1, v0, Laeb;->h:I

    .line 674
    .line 675
    invoke-virtual {p2, p0, p3}, Labn;->e(Laga;Lagy;)Ljava/lang/Object;

    .line 676
    .line 677
    .line 678
    move-result-object p0

    .line 679
    if-eq p0, v1, :cond_15

    .line 680
    .line 681
    :cond_13
    :goto_c
    sget-object v1, Lactx;->a:Lactx;

    .line 682
    .line 683
    goto :goto_d

    .line 684
    :cond_14
    new-instance p0, Ljava/lang/IllegalStateException;

    .line 685
    .line 686
    const-string p1, "Check failed."

    .line 687
    .line 688
    invoke-direct {p0, p1}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 689
    .line 690
    .line 691
    throw p0

    .line 692
    :cond_15
    :goto_d
    return-object v1

    .line 693
    :catchall_0
    move-exception p0

    .line 694
    monitor-exit v5

    .line 695
    throw p0

    .line 696
    nop

    .line 697
    :pswitch_data_0
    .packed-switch 0x0
        :pswitch_5
        :pswitch_4
        :pswitch_3
        :pswitch_2
        :pswitch_1
        :pswitch_0
        :pswitch_0
    .end packed-switch
.end method

.method public final g(Ljava/lang/String;Lafr;Ladco;Lacvx;)Ljava/lang/Object;
    .locals 12

    .line 1
    move-object/from16 v1, p4

    .line 2
    .line 3
    instance-of v2, v1, Laed;

    .line 4
    .line 5
    if-eqz v2, :cond_0

    .line 6
    .line 7
    move-object v2, v1

    .line 8
    check-cast v2, Laed;

    .line 9
    .line 10
    iget v3, v2, Laed;->f:I

    .line 11
    .line 12
    const/high16 v4, -0x80000000

    .line 13
    .line 14
    and-int v5, v3, v4

    .line 15
    .line 16
    if-eqz v5, :cond_0

    .line 17
    .line 18
    sub-int/2addr v3, v4

    .line 19
    iput v3, v2, Laed;->f:I

    .line 20
    .line 21
    goto :goto_0

    .line 22
    :cond_0
    new-instance v2, Laed;

    .line 23
    .line 24
    invoke-direct {v2, p0, v1}, Laed;-><init>(Laee;Lacvx;)V

    .line 25
    .line 26
    .line 27
    :goto_0
    iget-object v1, v2, Laed;->d:Ljava/lang/Object;

    .line 28
    .line 29
    sget-object v7, Lacwf;->a:Lacwf;

    .line 30
    .line 31
    iget v3, v2, Laed;->f:I

    .line 32
    .line 33
    const/4 v4, 0x2

    .line 34
    const/4 v5, 0x1

    .line 35
    const/4 v8, 0x0

    .line 36
    if-eqz v3, :cond_3

    .line 37
    .line 38
    if-eq v3, v5, :cond_2

    .line 39
    .line 40
    if-ne v3, v4, :cond_1

    .line 41
    .line 42
    iget-object v3, v2, Laed;->i:Labn;

    .line 43
    .line 44
    check-cast v3, Lagy;

    .line 45
    .line 46
    iget-object v3, v2, Laed;->b:Ljava/lang/Object;

    .line 47
    .line 48
    check-cast v3, Labn;

    .line 49
    .line 50
    iget-object v3, v2, Laed;->a:Ljava/lang/Object;

    .line 51
    .line 52
    iget-object v3, v2, Laed;->h:Lafr;

    .line 53
    .line 54
    iget-object v2, v2, Laed;->g:Ljava/lang/String;

    .line 55
    .line 56
    invoke-static {v1}, Lacsp;->P(Ljava/lang/Object;)V

    .line 57
    .line 58
    .line 59
    goto/16 :goto_3

    .line 60
    .line 61
    :cond_1
    new-instance v0, Ljava/lang/IllegalStateException;

    .line 62
    .line 63
    const-string v1, "call to \'resume\' before \'invoke\' with coroutine"

    .line 64
    .line 65
    invoke-direct {v0, v1}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 66
    .line 67
    .line 68
    throw v0

    .line 69
    :cond_2
    iget-object v3, v2, Laed;->c:Ljava/lang/Object;

    .line 70
    .line 71
    iget-object v3, v2, Laed;->i:Labn;

    .line 72
    .line 73
    iget-object v6, v2, Laed;->b:Ljava/lang/Object;

    .line 74
    .line 75
    iget-object v9, v2, Laed;->a:Ljava/lang/Object;

    .line 76
    .line 77
    iget-object v10, v2, Laed;->h:Lafr;

    .line 78
    .line 79
    iget-object v11, v2, Laed;->g:Ljava/lang/String;

    .line 80
    .line 81
    invoke-static {v1}, Lacsp;->P(Ljava/lang/Object;)V

    .line 82
    .line 83
    .line 84
    goto :goto_2

    .line 85
    :cond_3
    invoke-static {v1}, Lacsp;->P(Ljava/lang/Object;)V

    .line 86
    .line 87
    .line 88
    iget-object v1, p0, Laee;->f:Ljava/util/Set;

    .line 89
    .line 90
    invoke-interface {v1}, Ljava/util/Set;->iterator()Ljava/util/Iterator;

    .line 91
    .line 92
    .line 93
    move-result-object v1

    .line 94
    move-object v9, p2

    .line 95
    move-object v3, v1

    .line 96
    move-object v6, v2

    .line 97
    move-object v1, p1

    .line 98
    move-object v2, p3

    .line 99
    :goto_1
    invoke-interface {v3}, Ljava/util/Iterator;->hasNext()Z

    .line 100
    .line 101
    .line 102
    move-result v10

    .line 103
    if-eqz v10, :cond_5

    .line 104
    .line 105
    invoke-interface {v3}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 106
    .line 107
    .line 108
    move-result-object v10

    .line 109
    check-cast v10, Labn;

    .line 110
    .line 111
    invoke-virtual {v10}, Labn;->c()Ljava/lang/String;

    .line 112
    .line 113
    .line 114
    move-result-object v11

    .line 115
    invoke-static {v11, v1}, Lacyo;->k(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 116
    .line 117
    .line 118
    move-result v11

    .line 119
    if-eqz v11, :cond_4

    .line 120
    .line 121
    invoke-virtual {v10}, Labn;->a()Lagy;

    .line 122
    .line 123
    .line 124
    move-result-object v11

    .line 125
    if-nez v11, :cond_6

    .line 126
    .line 127
    invoke-virtual {v10}, Labn;->d()V

    .line 128
    .line 129
    .line 130
    iput-object v1, v6, Laed;->g:Ljava/lang/String;

    .line 131
    .line 132
    iput-object v9, v6, Laed;->h:Lafr;

    .line 133
    .line 134
    iput-object v2, v6, Laed;->a:Ljava/lang/Object;

    .line 135
    .line 136
    iput-object v3, v6, Laed;->b:Ljava/lang/Object;

    .line 137
    .line 138
    iput-object v10, v6, Laed;->i:Labn;

    .line 139
    .line 140
    iput-object v8, v6, Laed;->c:Ljava/lang/Object;

    .line 141
    .line 142
    iput v5, v6, Laed;->f:I

    .line 143
    .line 144
    invoke-virtual {v10, v6}, Labn;->b(Lacvx;)Ljava/lang/Object;

    .line 145
    .line 146
    .line 147
    move-result-object v11

    .line 148
    if-eq v11, v7, :cond_b

    .line 149
    .line 150
    move-object v11, v9

    .line 151
    move-object v9, v2

    .line 152
    move-object v2, v6

    .line 153
    move-object v6, v3

    .line 154
    move-object v3, v10

    .line 155
    move-object v10, v11

    .line 156
    move-object v11, v1

    .line 157
    :goto_2
    iget-object v1, p0, Laee;->f:Ljava/util/Set;

    .line 158
    .line 159
    invoke-interface {v1, v3}, Ljava/util/Set;->remove(Ljava/lang/Object;)Z

    .line 160
    .line 161
    .line 162
    move-object v3, v6

    .line 163
    move-object v1, v11

    .line 164
    move-object v6, v2

    .line 165
    move-object v2, v9

    .line 166
    move-object v9, v10

    .line 167
    :cond_4
    goto :goto_1

    .line 168
    :cond_5
    move-object v10, v8

    .line 169
    move-object v11, v10

    .line 170
    :cond_6
    if-nez v10, :cond_a

    .line 171
    .line 172
    move-object v3, v2

    .line 173
    iget-object v2, v9, Lafr;->b:Ljava/util/List;

    .line 174
    .line 175
    move-object v5, v3

    .line 176
    iget-object v3, v9, Lafr;->c:Lacxs;

    .line 177
    .line 178
    move-object v10, v5

    .line 179
    iget-object v5, p0, Laee;->a:Ladci;

    .line 180
    .line 181
    iput-object v1, v6, Laed;->g:Ljava/lang/String;

    .line 182
    .line 183
    iput-object v9, v6, Laed;->h:Lafr;

    .line 184
    .line 185
    iput-object v8, v6, Laed;->a:Ljava/lang/Object;

    .line 186
    .line 187
    iput-object v8, v6, Laed;->b:Ljava/lang/Object;

    .line 188
    .line 189
    iput-object v8, v6, Laed;->i:Labn;

    .line 190
    .line 191
    iput-object v8, v6, Laed;->c:Ljava/lang/Object;

    .line 192
    .line 193
    iput v4, v6, Laed;->f:I

    .line 194
    .line 195
    move-object v0, p0

    .line 196
    move-object v4, v10

    .line 197
    invoke-virtual/range {v0 .. v6}, Laee;->b(Ljava/lang/String;Ljava/util/List;Lacxs;Ladco;Ladci;Lacvx;)Ljava/lang/Object;

    .line 198
    .line 199
    .line 200
    move-result-object v2

    .line 201
    if-eq v2, v7, :cond_b

    .line 202
    .line 203
    move-object v3, v2

    .line 204
    move-object v2, v1

    .line 205
    move-object v1, v3

    .line 206
    move-object v3, v9

    .line 207
    :goto_3
    check-cast v1, Lads;

    .line 208
    .line 209
    instance-of v4, v1, Ladr;

    .line 210
    .line 211
    const-string v5, "PruningCameraDeviceManager: Failed to open "

    .line 212
    .line 213
    const-string v6, "CXCP"

    .line 214
    .line 215
    if-eqz v4, :cond_8

    .line 216
    .line 217
    check-cast v1, Ladr;

    .line 218
    .line 219
    iget-object v10, v1, Ladr;->a:Labn;

    .line 220
    .line 221
    invoke-virtual {v10}, Labn;->a()Lagy;

    .line 222
    .line 223
    .line 224
    move-result-object v11

    .line 225
    if-eqz v11, :cond_7

    .line 226
    .line 227
    invoke-static {v2}, Laju;->a(Ljava/lang/String;)Ljava/lang/String;

    .line 228
    .line 229
    .line 230
    move-result-object v1

    .line 231
    new-instance v2, Ljava/lang/StringBuilder;

    .line 232
    .line 233
    const-string v3, "PruningCameraDeviceManager: "

    .line 234
    .line 235
    invoke-direct {v2, v3}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    .line 236
    .line 237
    .line 238
    invoke-virtual {v2, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 239
    .line 240
    .line 241
    const-string v1, " opened successfully"

    .line 242
    .line 243
    invoke-virtual {v2, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 244
    .line 245
    .line 246
    invoke-virtual {v2}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 247
    .line 248
    .line 249
    move-result-object v1

    .line 250
    invoke-static {v6, v1}, Landroid/util/Log;->i(Ljava/lang/String;Ljava/lang/String;)I

    .line 251
    .line 252
    .line 253
    iget-object v0, p0, Laee;->f:Ljava/util/Set;

    .line 254
    .line 255
    invoke-interface {v0, v10}, Ljava/util/Set;->add(Ljava/lang/Object;)Z

    .line 256
    .line 257
    .line 258
    goto :goto_4

    .line 259
    :cond_7
    invoke-static {v2}, Laju;->a(Ljava/lang/String;)Ljava/lang/String;

    .line 260
    .line 261
    .line 262
    move-result-object v0

    .line 263
    new-instance v1, Ljava/lang/StringBuilder;

    .line 264
    .line 265
    invoke-direct {v1, v5}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    .line 266
    .line 267
    .line 268
    invoke-virtual {v1, v0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 269
    .line 270
    .line 271
    const-string v0, ": Camera may have been closed (possibly due to an error) immediately after opening"

    .line 272
    .line 273
    invoke-virtual {v1, v0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 274
    .line 275
    .line 276
    invoke-virtual {v1}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 277
    .line 278
    .line 279
    move-result-object v0

    .line 280
    invoke-static {v6, v0}, Landroid/util/Log;->i(Ljava/lang/String;Ljava/lang/String;)I

    .line 281
    .line 282
    .line 283
    iget-object v0, v3, Lafr;->a:Laga;

    .line 284
    .line 285
    invoke-virtual {v0, v8}, Laga;->a(Lza;)V

    .line 286
    .line 287
    .line 288
    new-instance v7, Ladt;

    .line 289
    .line 290
    invoke-direct {v7, v8}, Ladt;-><init>(Lza;)V

    .line 291
    .line 292
    .line 293
    goto :goto_5

    .line 294
    :cond_8
    instance-of v0, v1, Ladq;

    .line 295
    .line 296
    if-eqz v0, :cond_9

    .line 297
    .line 298
    invoke-static {v2}, Laju;->a(Ljava/lang/String;)Ljava/lang/String;

    .line 299
    .line 300
    .line 301
    move-result-object v0

    .line 302
    invoke-virtual {v5, v0}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 303
    .line 304
    .line 305
    move-result-object v0

    .line 306
    invoke-static {v6, v0}, Landroid/util/Log;->i(Ljava/lang/String;Ljava/lang/String;)I

    .line 307
    .line 308
    .line 309
    iget-object v0, v3, Lafr;->a:Laga;

    .line 310
    .line 311
    check-cast v1, Ladq;

    .line 312
    .line 313
    iget-object v1, v1, Ladq;->a:Lza;

    .line 314
    .line 315
    invoke-virtual {v0, v1}, Laga;->a(Lza;)V

    .line 316
    .line 317
    .line 318
    new-instance v7, Ladt;

    .line 319
    .line 320
    invoke-direct {v7, v1}, Ladt;-><init>(Lza;)V

    .line 321
    .line 322
    .line 323
    goto :goto_5

    .line 324
    :cond_9
    new-instance v0, Lacti;

    .line 325
    .line 326
    invoke-direct {v0}, Lacti;-><init>()V

    .line 327
    .line 328
    .line 329
    throw v0

    .line 330
    :cond_a
    :goto_4
    new-instance v7, Ladu;

    .line 331
    .line 332
    if-eqz v11, :cond_c

    .line 333
    .line 334
    invoke-direct {v7, v10, v11}, Ladu;-><init>(Labn;Lagy;)V

    .line 335
    .line 336
    .line 337
    :cond_b
    :goto_5
    return-object v7

    .line 338
    :cond_c
    new-instance v0, Ljava/lang/IllegalStateException;

    .line 339
    .line 340
    const-string v1, "Required value was null."

    .line 341
    .line 342
    invoke-direct {v0, v1}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 343
    .line 344
    .line 345
    throw v0
.end method
