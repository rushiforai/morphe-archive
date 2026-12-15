.class public final Ltkw;
.super Ljava/lang/Object;
.source "PG"


# instance fields
.field public final a:Ladci;

.field public b:Ljava/util/Set;

.field private final c:Ljava/util/Set;

.field private final d:Lbua;

.field private final e:Ladno;


# direct methods
.method public constructor <init>(Lbua;Ladci;)V
    .locals 1

    .line 1
    if-nez p1, :cond_0

    .line 2
    .line 3
    const-string v0, "dataStore"

    .line 4
    .line 5
    invoke-static {v0}, Lacyo;->i(Ljava/lang/String;)V

    .line 6
    .line 7
    .line 8
    :cond_0
    if-nez p2, :cond_1

    .line 9
    .line 10
    const-string v0, "lightweightScope"

    .line 11
    .line 12
    invoke-static {v0}, Lacyo;->i(Ljava/lang/String;)V

    .line 13
    .line 14
    .line 15
    :cond_1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 16
    .line 17
    .line 18
    iput-object p1, p0, Ltkw;->d:Lbua;

    .line 19
    .line 20
    iput-object p2, p0, Ltkw;->a:Ladci;

    .line 21
    .line 22
    new-instance p1, Ljava/util/LinkedHashSet;

    .line 23
    .line 24
    invoke-direct {p1}, Ljava/util/LinkedHashSet;-><init>()V

    .line 25
    .line 26
    .line 27
    iput-object p1, p0, Ltkw;->c:Ljava/util/Set;

    .line 28
    .line 29
    new-instance p1, Ladno;

    .line 30
    .line 31
    invoke-direct {p1}, Ladno;-><init>()V

    .line 32
    .line 33
    .line 34
    iput-object p1, p0, Ltkw;->e:Ladno;

    .line 35
    .line 36
    sget-object p1, Lacuq;->a:Lacuq;

    .line 37
    .line 38
    iput-object p1, p0, Ltkw;->b:Ljava/util/Set;

    .line 39
    .line 40
    return-void
.end method


# virtual methods
.method public final a(Lacvx;)Ljava/lang/Object;
    .locals 6

    .line 1
    instance-of v0, p1, Ltku;

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    move-object v0, p1

    .line 6
    check-cast v0, Ltku;

    .line 7
    .line 8
    iget v1, v0, Ltku;->c:I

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
    iput v1, v0, Ltku;->c:I

    .line 18
    .line 19
    goto :goto_0

    .line 20
    :cond_0
    new-instance v0, Ltku;

    .line 21
    .line 22
    invoke-direct {v0, p0, p1}, Ltku;-><init>(Ltkw;Lacvx;)V

    .line 23
    .line 24
    .line 25
    :goto_0
    iget-object p1, v0, Ltku;->a:Ljava/lang/Object;

    .line 26
    .line 27
    sget-object v1, Lacwf;->a:Lacwf;

    .line 28
    .line 29
    iget v2, v0, Ltku;->c:I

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
    iget-object v0, v0, Ltku;->d:Ladno;

    .line 40
    .line 41
    :try_start_0
    invoke-static {p1}, Lacsp;->P(Ljava/lang/Object;)V
    :try_end_0
    .catch Ljava/io/IOException; {:try_start_0 .. :try_end_0} :catch_1
    .catchall {:try_start_0 .. :try_end_0} :catchall_1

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
    iget-object v2, v0, Ltku;->d:Ladno;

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
    invoke-static {}, Lsqy;->a()Z

    .line 64
    .line 65
    .line 66
    move-result p1

    .line 67
    if-nez p1, :cond_4

    .line 68
    .line 69
    sget-object v1, Lactx;->a:Lactx;

    .line 70
    .line 71
    goto :goto_5

    .line 72
    :cond_4
    iget-object p1, p0, Ltkw;->e:Ladno;

    .line 73
    .line 74
    iput-object p1, v0, Ltku;->d:Ladno;

    .line 75
    .line 76
    iput v4, v0, Ltku;->c:I

    .line 77
    .line 78
    invoke-virtual {p1, v0}, Ladno;->b(Lacvx;)Ljava/lang/Object;

    .line 79
    .line 80
    .line 81
    move-result-object v2

    .line 82
    if-eq v2, v1, :cond_7

    .line 83
    .line 84
    :goto_1
    :try_start_1
    iget-object v2, p0, Ltkw;->d:Lbua;

    .line 85
    .line 86
    iget-object v2, v2, Lbua;->d:Ladhd;

    .line 87
    .line 88
    iput-object p1, v0, Ltku;->d:Ladno;

    .line 89
    .line 90
    iput v3, v0, Ltku;->c:I

    .line 91
    .line 92
    invoke-static {v2, v0}, Lacyo;->aF(Ladhd;Lacvx;)Ljava/lang/Object;

    .line 93
    .line 94
    .line 95
    move-result-object v0
    :try_end_1
    .catch Ljava/io/IOException; {:try_start_1 .. :try_end_1} :catch_0
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 96
    if-eq v0, v1, :cond_7

    .line 97
    .line 98
    move-object v5, v0

    .line 99
    move-object v0, p1

    .line 100
    move-object p1, v5

    .line 101
    :goto_2
    :try_start_2
    check-cast p1, Ltkt;
    :try_end_2
    .catch Ljava/io/IOException; {:try_start_2 .. :try_end_2} :catch_1
    .catchall {:try_start_2 .. :try_end_2} :catchall_1

    .line 102
    .line 103
    goto :goto_3

    .line 104
    :catchall_0
    move-exception p0

    .line 105
    move-object v0, p1

    .line 106
    goto :goto_6

    .line 107
    :catch_0
    move-object v0, p1

    .line 108
    :catch_1
    :try_start_3
    sget-object p1, Ltkt;->a:Ltkt;

    .line 109
    .line 110
    if-nez p1, :cond_5

    .line 111
    .line 112
    invoke-static {}, Lacyo;->g()V

    .line 113
    .line 114
    .line 115
    :cond_5
    :goto_3
    iget-object p1, p1, Ltkt;->b:Laayf;

    .line 116
    .line 117
    invoke-static {p1}, Lj$/util/DesugarCollections;->unmodifiableMap(Ljava/util/Map;)Ljava/util/Map;

    .line 118
    .line 119
    .line 120
    move-result-object p1

    .line 121
    invoke-interface {p1}, Ljava/util/Map;->keySet()Ljava/util/Set;

    .line 122
    .line 123
    .line 124
    move-result-object p1

    .line 125
    new-instance v1, Ljava/util/ArrayList;

    .line 126
    .line 127
    const/16 v2, 0xa

    .line 128
    .line 129
    invoke-static {p1, v2}, Lzws;->aw(Ljava/lang/Iterable;I)I

    .line 130
    .line 131
    .line 132
    move-result v2

    .line 133
    invoke-direct {v1, v2}, Ljava/util/ArrayList;-><init>(I)V

    .line 134
    .line 135
    .line 136
    invoke-interface {p1}, Ljava/lang/Iterable;->iterator()Ljava/util/Iterator;

    .line 137
    .line 138
    .line 139
    move-result-object p1

    .line 140
    :goto_4
    invoke-interface {p1}, Ljava/util/Iterator;->hasNext()Z

    .line 141
    .line 142
    .line 143
    move-result v2

    .line 144
    if-eqz v2, :cond_6

    .line 145
    .line 146
    invoke-interface {p1}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 147
    .line 148
    .line 149
    move-result-object v2

    .line 150
    check-cast v2, Ljava/lang/String;

    .line 151
    .line 152
    invoke-static {v2}, Ljava/util/Locale;->forLanguageTag(Ljava/lang/String;)Ljava/util/Locale;

    .line 153
    .line 154
    .line 155
    move-result-object v2

    .line 156
    invoke-interface {v1, v2}, Ljava/util/Collection;->add(Ljava/lang/Object;)Z

    .line 157
    .line 158
    .line 159
    goto :goto_4

    .line 160
    :cond_6
    iget-object p1, p0, Ltkw;->c:Ljava/util/Set;

    .line 161
    .line 162
    invoke-interface {p1}, Ljava/util/Set;->clear()V

    .line 163
    .line 164
    .line 165
    invoke-interface {p1, v1}, Ljava/util/Set;->addAll(Ljava/util/Collection;)Z

    .line 166
    .line 167
    .line 168
    invoke-static {p1}, Lzws;->bj(Ljava/lang/Iterable;)Ljava/util/Set;

    .line 169
    .line 170
    .line 171
    move-result-object p1

    .line 172
    iput-object p1, p0, Ltkw;->b:Ljava/util/Set;
    :try_end_3
    .catchall {:try_start_3 .. :try_end_3} :catchall_1

    .line 173
    .line 174
    invoke-virtual {v0}, Ladno;->d()V

    .line 175
    .line 176
    .line 177
    sget-object v1, Lactx;->a:Lactx;

    .line 178
    .line 179
    :cond_7
    :goto_5
    return-object v1

    .line 180
    :catchall_1
    move-exception p0

    .line 181
    :goto_6
    invoke-virtual {v0}, Ladno;->d()V

    .line 182
    .line 183
    .line 184
    throw p0
.end method

.method public final b(Ljava/util/Collection;Lacvx;)Ljava/lang/Object;
    .locals 7

    .line 1
    instance-of v0, p2, Ltkv;

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    move-object v0, p2

    .line 6
    check-cast v0, Ltkv;

    .line 7
    .line 8
    iget v1, v0, Ltkv;->d:I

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
    iput v1, v0, Ltkv;->d:I

    .line 18
    .line 19
    goto :goto_0

    .line 20
    :cond_0
    new-instance v0, Ltkv;

    .line 21
    .line 22
    invoke-direct {v0, p0, p2}, Ltkv;-><init>(Ltkw;Lacvx;)V

    .line 23
    .line 24
    .line 25
    :goto_0
    iget-object p2, v0, Ltkv;->b:Ljava/lang/Object;

    .line 26
    .line 27
    sget-object v1, Lacwf;->a:Lacwf;

    .line 28
    .line 29
    iget v2, v0, Ltkv;->d:I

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
    iget-object p0, v0, Ltkv;->a:Ljava/lang/Object;

    .line 40
    .line 41
    check-cast p0, Ladno;

    .line 42
    .line 43
    :try_start_0
    invoke-static {p2}, Lacsp;->P(Ljava/lang/Object;)V
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 44
    .line 45
    .line 46
    goto :goto_2

    .line 47
    :catchall_0
    move-exception p1

    .line 48
    goto :goto_4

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
    iget-object p1, v0, Ltkv;->e:Ladno;

    .line 58
    .line 59
    iget-object v2, v0, Ltkv;->a:Ljava/lang/Object;

    .line 60
    .line 61
    check-cast v2, Ljava/util/Collection;

    .line 62
    .line 63
    invoke-static {p2}, Lacsp;->P(Ljava/lang/Object;)V

    .line 64
    .line 65
    .line 66
    goto :goto_1

    .line 67
    :cond_3
    invoke-static {p2}, Lacsp;->P(Ljava/lang/Object;)V

    .line 68
    .line 69
    .line 70
    invoke-static {}, Lsqy;->a()Z

    .line 71
    .line 72
    .line 73
    move-result p2

    .line 74
    if-nez p2, :cond_4

    .line 75
    .line 76
    sget-object v1, Lactx;->a:Lactx;

    .line 77
    .line 78
    goto :goto_3

    .line 79
    :cond_4
    iget-object p2, p0, Ltkw;->e:Ladno;

    .line 80
    .line 81
    iput-object p1, v0, Ltkv;->a:Ljava/lang/Object;

    .line 82
    .line 83
    iput-object p2, v0, Ltkv;->e:Ladno;

    .line 84
    .line 85
    iput v4, v0, Ltkv;->d:I

    .line 86
    .line 87
    invoke-virtual {p2, v0}, Ladno;->b(Lacvx;)Ljava/lang/Object;

    .line 88
    .line 89
    .line 90
    move-result-object v2

    .line 91
    if-eq v2, v1, :cond_6

    .line 92
    .line 93
    move-object v2, p1

    .line 94
    move-object p1, p2

    .line 95
    :goto_1
    :try_start_1
    iget-object p2, p0, Ltkw;->c:Ljava/util/Set;

    .line 96
    .line 97
    invoke-interface {p2, v2}, Ljava/util/Set;->addAll(Ljava/util/Collection;)Z

    .line 98
    .line 99
    .line 100
    move-result v4

    .line 101
    invoke-static {p2}, Lzws;->bj(Ljava/lang/Iterable;)Ljava/util/Set;

    .line 102
    .line 103
    .line 104
    move-result-object p2

    .line 105
    iput-object p2, p0, Ltkw;->b:Ljava/util/Set;

    .line 106
    .line 107
    if-eqz v4, :cond_5

    .line 108
    .line 109
    iget-object p0, p0, Ltkw;->d:Lbua;

    .line 110
    .line 111
    new-instance p2, Laer;

    .line 112
    .line 113
    const/4 v4, 0x3

    .line 114
    const/4 v5, 0x0

    .line 115
    invoke-direct {p2, v2, v5, v4}, Laer;-><init>(Ljava/util/Collection;Lacvx;I)V

    .line 116
    .line 117
    .line 118
    iput-object p1, v0, Ltkv;->a:Ljava/lang/Object;

    .line 119
    .line 120
    iput-object v5, v0, Ltkv;->e:Ladno;

    .line 121
    .line 122
    iput v3, v0, Ltkv;->d:I

    .line 123
    .line 124
    invoke-virtual {p0, p2, v0}, Lbua;->g(Lacxw;Lacvx;)Ljava/lang/Object;

    .line 125
    .line 126
    .line 127
    move-result-object p0
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_1

    .line 128
    if-eq p0, v1, :cond_6

    .line 129
    .line 130
    :cond_5
    move-object p0, p1

    .line 131
    :goto_2
    invoke-virtual {p0}, Ladno;->d()V

    .line 132
    .line 133
    .line 134
    sget-object v1, Lactx;->a:Lactx;

    .line 135
    .line 136
    :cond_6
    :goto_3
    return-object v1

    .line 137
    :catchall_1
    move-exception p0

    .line 138
    move-object v6, p1

    .line 139
    move-object p1, p0

    .line 140
    move-object p0, v6

    .line 141
    :goto_4
    invoke-virtual {p0}, Ladno;->d()V

    .line 142
    .line 143
    .line 144
    throw p1
.end method
