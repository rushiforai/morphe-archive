.class public final Llbl;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Llbs;


# instance fields
.field final synthetic a:Llbo;

.field private final b:Ljava/lang/String;

.field private final c:Lwzu;

.field private final d:I


# direct methods
.method public constructor <init>(Llbo;Ljava/lang/String;Lwzu;I)V
    .locals 0

    .line 1
    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Llbl;->a:Llbo;

    .line 5
    .line 6
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 7
    .line 8
    .line 9
    iput-object p2, p0, Llbl;->b:Ljava/lang/String;

    .line 10
    .line 11
    iput-object p3, p0, Llbl;->c:Lwzu;

    .line 12
    .line 13
    iput p4, p0, Llbl;->d:I

    .line 14
    .line 15
    return-void
.end method


# virtual methods
.method public final a()Lycb;
    .locals 2

    .line 1
    new-instance v0, Liuo;

    .line 2
    .line 3
    const/16 v1, 0x9

    .line 4
    .line 5
    invoke-direct {v0, p0, v1}, Liuo;-><init>(Ljava/lang/Object;I)V

    .line 6
    .line 7
    .line 8
    iget-object p0, p0, Llbl;->a:Llbo;

    .line 9
    .line 10
    iget-object p0, p0, Llbo;->a:Lyce;

    .line 11
    .line 12
    invoke-interface {p0, v0}, Lyce;->hW(Ljava/util/concurrent/Callable;)Lycb;

    .line 13
    .line 14
    .line 15
    move-result-object p0

    .line 16
    return-object p0
.end method

.method public final synthetic b()Llbt;
    .locals 9

    .line 1
    :try_start_0
    new-instance v0, Ljava/net/URL;

    .line 2
    .line 3
    iget-object v1, p0, Llbl;->b:Ljava/lang/String;

    .line 4
    .line 5
    invoke-direct {v0, v1}, Ljava/net/URL;-><init>(Ljava/lang/String;)V
    :try_end_0
    .catch Ljava/net/MalformedURLException; {:try_start_0 .. :try_end_0} :catch_7

    .line 6
    .line 7
    .line 8
    invoke-static {}, Llbo;->d()V

    .line 9
    .line 10
    .line 11
    const/4 v1, 0x0

    .line 12
    const/4 v2, 0x0

    .line 13
    :try_start_1
    invoke-virtual {v0}, Ljava/net/URL;->openConnection()Ljava/net/URLConnection;

    .line 14
    .line 15
    .line 16
    move-result-object v0
    :try_end_1
    .catch Llbp; {:try_start_1 .. :try_end_1} :catch_6
    .catch Ljava/io/IOException; {:try_start_1 .. :try_end_1} :catch_5
    .catchall {:try_start_1 .. :try_end_1} :catchall_2

    .line 17
    const v3, 0x1d4c0

    .line 18
    .line 19
    .line 20
    :try_start_2
    invoke-virtual {v0, v3}, Ljava/net/URLConnection;->setConnectTimeout(I)V

    .line 21
    .line 22
    .line 23
    invoke-virtual {v0, v3}, Ljava/net/URLConnection;->setReadTimeout(I)V

    .line 24
    .line 25
    .line 26
    instance-of v3, v0, Ljava/net/HttpURLConnection;

    .line 27
    .line 28
    const/4 v4, 0x1

    .line 29
    if-eqz v3, :cond_0

    .line 30
    .line 31
    move-object v3, v0

    .line 32
    check-cast v3, Ljava/net/HttpURLConnection;

    .line 33
    .line 34
    invoke-virtual {v3, v4}, Ljava/net/HttpURLConnection;->setInstanceFollowRedirects(Z)V

    .line 35
    .line 36
    .line 37
    :cond_0
    iget-object v3, p0, Llbl;->c:Lwzu;

    .line 38
    .line 39
    invoke-virtual {v3}, Lwzu;->r()Lxaf;

    .line 40
    .line 41
    .line 42
    move-result-object v5

    .line 43
    invoke-virtual {v5}, Lxaf;->k()Lxfo;

    .line 44
    .line 45
    .line 46
    move-result-object v5

    .line 47
    :goto_0
    invoke-interface {v5}, Ljava/util/Iterator;->hasNext()Z

    .line 48
    .line 49
    .line 50
    move-result v6

    .line 51
    if-eqz v6, :cond_2

    .line 52
    .line 53
    invoke-interface {v5}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 54
    .line 55
    .line 56
    move-result-object v6

    .line 57
    check-cast v6, Ljava/lang/String;

    .line 58
    .line 59
    invoke-virtual {v3, v6}, Lwzu;->a(Ljava/lang/Object;)Lwyn;

    .line 60
    .line 61
    .line 62
    move-result-object v7

    .line 63
    invoke-virtual {v7}, Lwyn;->k()Lxfo;

    .line 64
    .line 65
    .line 66
    move-result-object v7

    .line 67
    :goto_1
    invoke-interface {v7}, Ljava/util/Iterator;->hasNext()Z

    .line 68
    .line 69
    .line 70
    move-result v8

    .line 71
    if-eqz v8, :cond_1

    .line 72
    .line 73
    invoke-interface {v7}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 74
    .line 75
    .line 76
    move-result-object v8

    .line 77
    check-cast v8, Ljava/lang/String;

    .line 78
    .line 79
    invoke-virtual {v0, v6, v8}, Ljava/net/URLConnection;->addRequestProperty(Ljava/lang/String;Ljava/lang/String;)V

    .line 80
    .line 81
    .line 82
    goto :goto_1

    .line 83
    :cond_1
    goto :goto_0

    .line 84
    :cond_2
    iget v3, p0, Llbl;->d:I

    .line 85
    .line 86
    if-eqz v3, :cond_3

    .line 87
    .line 88
    invoke-static {}, Landroid/net/TrafficStats;->getThreadStatsTag()I

    .line 89
    .line 90
    .line 91
    move-result v5

    .line 92
    invoke-static {v3}, Landroid/net/TrafficStats;->setThreadStatsTag(I)V
    :try_end_2
    .catch Llbp; {:try_start_2 .. :try_end_2} :catch_4
    .catch Ljava/io/IOException; {:try_start_2 .. :try_end_2} :catch_3
    .catchall {:try_start_2 .. :try_end_2} :catchall_1

    .line 93
    .line 94
    .line 95
    move v2, v5

    .line 96
    goto :goto_2

    .line 97
    :cond_3
    move v4, v2

    .line 98
    :goto_2
    :try_start_3
    invoke-static {}, Llbo;->d()V

    .line 99
    .line 100
    .line 101
    invoke-virtual {v0}, Ljava/net/URLConnection;->connect()V

    .line 102
    .line 103
    .line 104
    invoke-static {}, Llbo;->d()V

    .line 105
    .line 106
    .line 107
    instance-of v3, v0, Ljava/net/HttpURLConnection;

    .line 108
    .line 109
    if-eqz v3, :cond_5

    .line 110
    .line 111
    move-object v3, v0

    .line 112
    check-cast v3, Ljava/net/HttpURLConnection;
    :try_end_3
    .catch Llbp; {:try_start_3 .. :try_end_3} :catch_2
    .catch Ljava/io/IOException; {:try_start_3 .. :try_end_3} :catch_1
    .catchall {:try_start_3 .. :try_end_3} :catchall_0

    .line 113
    .line 114
    :try_start_4
    invoke-virtual {v3}, Ljava/net/HttpURLConnection;->getInputStream()Ljava/io/InputStream;

    .line 115
    .line 116
    .line 117
    move-result-object v5
    :try_end_4
    .catch Ljava/io/IOException; {:try_start_4 .. :try_end_4} :catch_0
    .catchall {:try_start_4 .. :try_end_4} :catchall_0

    .line 118
    goto :goto_3

    .line 119
    :catch_0
    move-object v5, v1

    .line 120
    :goto_3
    :try_start_5
    invoke-virtual {v3}, Ljava/net/HttpURLConnection;->getResponseCode()I

    .line 121
    .line 122
    .line 123
    move-result v6

    .line 124
    const/16 v7, 0x190

    .line 125
    .line 126
    if-lt v6, v7, :cond_6

    .line 127
    .line 128
    invoke-virtual {v3}, Ljava/net/HttpURLConnection;->getResponseMessage()Ljava/lang/String;

    .line 129
    .line 130
    .line 131
    move-result-object p0

    .line 132
    invoke-virtual {v3}, Ljava/net/HttpURLConnection;->getHeaderFields()Ljava/util/Map;

    .line 133
    .line 134
    .line 135
    move-result-object v1

    .line 136
    if-eqz v5, :cond_4

    .line 137
    .line 138
    invoke-virtual {v5}, Ljava/io/InputStream;->close()V

    .line 139
    .line 140
    .line 141
    :cond_4
    new-instance v3, Llbp;

    .line 142
    .line 143
    invoke-static {v6, v1, p0}, Llbj;->b(ILjava/util/Map;Ljava/lang/String;)Llbj;

    .line 144
    .line 145
    .line 146
    move-result-object p0

    .line 147
    invoke-direct {v3, p0}, Llbp;-><init>(Llbj;)V

    .line 148
    .line 149
    .line 150
    throw v3

    .line 151
    :cond_5
    const/16 v6, 0xc8

    .line 152
    .line 153
    :cond_6
    invoke-static {}, Llbo;->d()V

    .line 154
    .line 155
    .line 156
    new-instance v3, Llbn;

    .line 157
    .line 158
    iget-object p0, p0, Llbl;->a:Llbo;

    .line 159
    .line 160
    invoke-direct {v3, p0, v0, v6}, Llbn;-><init>(Llbo;Ljava/net/URLConnection;I)V
    :try_end_5
    .catch Llbp; {:try_start_5 .. :try_end_5} :catch_2
    .catch Ljava/io/IOException; {:try_start_5 .. :try_end_5} :catch_1
    .catchall {:try_start_5 .. :try_end_5} :catchall_0

    .line 161
    .line 162
    .line 163
    invoke-static {v1}, Llbo;->c(Ljava/net/URLConnection;)V

    .line 164
    .line 165
    .line 166
    if-eqz v4, :cond_7

    .line 167
    .line 168
    invoke-static {v2}, Landroid/net/TrafficStats;->setThreadStatsTag(I)V

    .line 169
    .line 170
    .line 171
    :cond_7
    return-object v3

    .line 172
    :catchall_0
    move-exception p0

    .line 173
    move-object v1, v0

    .line 174
    goto :goto_9

    .line 175
    :catch_1
    move-exception p0

    .line 176
    move-object v1, v0

    .line 177
    goto :goto_6

    .line 178
    :catch_2
    move-exception p0

    .line 179
    move-object v1, v0

    .line 180
    goto :goto_8

    .line 181
    :catchall_1
    move-exception p0

    .line 182
    move-object v1, v0

    .line 183
    goto :goto_4

    .line 184
    :catch_3
    move-exception p0

    .line 185
    move-object v1, v0

    .line 186
    goto :goto_5

    .line 187
    :catch_4
    move-exception p0

    .line 188
    move-object v1, v0

    .line 189
    goto :goto_7

    .line 190
    :catchall_2
    move-exception p0

    .line 191
    :goto_4
    move v0, v2

    .line 192
    goto :goto_a

    .line 193
    :catch_5
    move-exception p0

    .line 194
    :goto_5
    move v4, v2

    .line 195
    :goto_6
    :try_start_6
    new-instance v0, Llbp;

    .line 196
    .line 197
    invoke-direct {v0, p0}, Llbp;-><init>(Ljava/lang/Throwable;)V

    .line 198
    .line 199
    .line 200
    throw v0

    .line 201
    :catch_6
    move-exception p0

    .line 202
    :goto_7
    move v4, v2

    .line 203
    :goto_8
    throw p0
    :try_end_6
    .catchall {:try_start_6 .. :try_end_6} :catchall_3

    .line 204
    :catchall_3
    move-exception p0

    .line 205
    :goto_9
    move v0, v2

    .line 206
    move v2, v4

    .line 207
    :goto_a
    invoke-static {v1}, Llbo;->c(Ljava/net/URLConnection;)V

    .line 208
    .line 209
    .line 210
    if-eqz v2, :cond_8

    .line 211
    .line 212
    invoke-static {v0}, Landroid/net/TrafficStats;->setThreadStatsTag(I)V

    .line 213
    .line 214
    .line 215
    :cond_8
    throw p0

    .line 216
    :catch_7
    move-exception p0

    .line 217
    new-instance v0, Llbp;

    .line 218
    .line 219
    invoke-direct {v0, p0}, Llbp;-><init>(Ljava/lang/Throwable;)V

    .line 220
    .line 221
    .line 222
    throw v0
.end method
