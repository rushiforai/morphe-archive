.class public final Lqon;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lqno;


# static fields
.field public static final a:Lxhg;


# instance fields
.field public final b:Lqoq;

.field private final c:Lqnq;

.field private final d:Lqhw;


# direct methods
.method static constructor <clinit>()V
    .locals 1

    .line 1
    const-string v0, "com/google/android/libraries/inputmethod/net/okhttp3/OkHttp3Client"

    .line 2
    .line 3
    invoke-static {v0}, Lxhg;->i(Ljava/lang/String;)Lxhg;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    sput-object v0, Lqon;->a:Lxhg;

    .line 8
    .line 9
    return-void
.end method

.method public constructor <init>(Landroid/content/Context;Lqnq;)V
    .locals 1

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    invoke-static {}, Lqht;->b()Lqhw;

    .line 5
    .line 6
    .line 7
    move-result-object v0

    .line 8
    iput-object v0, p0, Lqon;->d:Lqhw;

    .line 9
    .line 10
    new-instance v0, Lqoq;

    .line 11
    .line 12
    invoke-direct {v0, p1, p2}, Lqoq;-><init>(Landroid/content/Context;Lqnq;)V

    .line 13
    .line 14
    .line 15
    iput-object v0, p0, Lqon;->b:Lqoq;

    .line 16
    .line 17
    iput-object p2, p0, Lqon;->c:Lqnq;

    .line 18
    .line 19
    return-void
.end method

.method public static a(Landroid/content/Context;Ljava/lang/String;Ljava/util/List;)Lacbh;
    .locals 3

    .line 1
    new-instance v0, Lacpn;

    .line 2
    .line 3
    const/16 v1, 0x1bb

    .line 4
    .line 5
    invoke-direct {v0, p1, v1}, Lacpn;-><init>(Ljava/lang/String;I)V

    .line 6
    .line 7
    .line 8
    invoke-static {p0}, Lqnu;->s(Landroid/content/Context;)Ljava/lang/String;

    .line 9
    .line 10
    .line 11
    move-result-object p0

    .line 12
    invoke-virtual {v0, p0}, Labzx;->g(Ljava/lang/String;)V

    .line 13
    .line 14
    .line 15
    iget-object p0, v0, Lacpn;->e:Lackz;

    .line 16
    .line 17
    invoke-virtual {p0, p2}, Lackz;->e(Ljava/util/List;)V

    .line 18
    .line 19
    .line 20
    const/4 p1, 0x1

    .line 21
    new-array p2, p1, [Labzc;

    .line 22
    .line 23
    new-instance v1, Lqol;

    .line 24
    .line 25
    invoke-direct {v1}, Lqol;-><init>()V

    .line 26
    .line 27
    .line 28
    const/4 v2, 0x0

    .line 29
    aput-object v1, p2, v2

    .line 30
    .line 31
    invoke-virtual {v0, p2}, Labzx;->e([Labzc;)V

    .line 32
    .line 33
    .line 34
    iput-boolean p1, p0, Lackz;->r:Z

    .line 35
    .line 36
    invoke-virtual {v0}, Labzx;->a()Lacbh;

    .line 37
    .line 38
    .line 39
    move-result-object p0

    .line 40
    return-object p0
.end method

.method public static b(Ljava/lang/Exception;Luhj;)Lqnx;
    .locals 1

    .line 1
    invoke-static {}, Lqnx;->a()Lqnw;

    .line 2
    .line 3
    .line 4
    move-result-object v0

    .line 5
    iput-object p0, v0, Lqnw;->a:Ljava/lang/Exception;

    .line 6
    .line 7
    const/4 p0, 0x0

    .line 8
    invoke-virtual {v0, p0}, Lqnw;->e(Z)V

    .line 9
    .line 10
    .line 11
    invoke-virtual {p1, v0}, Luhj;->a(Lqnw;)Lqnx;

    .line 12
    .line 13
    .line 14
    move-result-object p0

    .line 15
    return-object p0
.end method


# virtual methods
.method public final c(Lqnu;)Lycb;
    .locals 7

    .line 1
    const-string v0, "Cache-Control"

    .line 2
    .line 3
    invoke-static {}, Landroid/os/SystemClock;->elapsedRealtime()J

    .line 4
    .line 5
    .line 6
    move-result-wide v1

    .line 7
    new-instance v3, Luhj;

    .line 8
    .line 9
    iget-object v4, p0, Lqon;->d:Lqhw;

    .line 10
    .line 11
    invoke-direct {v3, v4, p1, v1, v2}, Luhj;-><init>(Lqhw;Lqnu;J)V

    .line 12
    .line 13
    .line 14
    :try_start_0
    new-instance v1, Ladsy;

    .line 15
    .line 16
    invoke-direct {v1}, Ladsy;-><init>()V

    .line 17
    .line 18
    .line 19
    iget-object v2, p1, Lqnu;->g:Landroid/net/Uri;

    .line 20
    .line 21
    invoke-virtual {v2}, Landroid/net/Uri;->toString()Ljava/lang/String;

    .line 22
    .line 23
    .line 24
    move-result-object v2

    .line 25
    const-string v4, "url"

    .line 26
    .line 27
    invoke-static {v2, v4}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 28
    .line 29
    .line 30
    const-string v4, "ws:"

    .line 31
    .line 32
    const/4 v5, 0x1

    .line 33
    invoke-static {v2, v4, v5}, Lacyo;->Y(Ljava/lang/String;Ljava/lang/String;Z)Z

    .line 34
    .line 35
    .line 36
    move-result v4
    :try_end_0
    .catch Ljava/lang/IllegalArgumentException; {:try_start_0 .. :try_end_0} :catch_0

    .line 37
    const-string v6, "substring(...)"

    .line 38
    .line 39
    if-eqz v4, :cond_0

    .line 40
    .line 41
    const/4 v4, 0x3

    .line 42
    :try_start_1
    invoke-virtual {v2, v4}, Ljava/lang/String;->substring(I)Ljava/lang/String;

    .line 43
    .line 44
    .line 45
    move-result-object v2

    .line 46
    invoke-static {v2, v6}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 47
    .line 48
    .line 49
    const-string v4, "http:"

    .line 50
    .line 51
    invoke-static {v2}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 52
    .line 53
    .line 54
    move-result-object v2

    .line 55
    invoke-virtual {v4, v2}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 56
    .line 57
    .line 58
    move-result-object v2

    .line 59
    goto :goto_0

    .line 60
    :cond_0
    const-string v4, "wss:"

    .line 61
    .line 62
    invoke-static {v2, v4, v5}, Lacyo;->Y(Ljava/lang/String;Ljava/lang/String;Z)Z

    .line 63
    .line 64
    .line 65
    move-result v4

    .line 66
    if-eqz v4, :cond_1

    .line 67
    .line 68
    const/4 v4, 0x4

    .line 69
    invoke-virtual {v2, v4}, Ljava/lang/String;->substring(I)Ljava/lang/String;

    .line 70
    .line 71
    .line 72
    move-result-object v2

    .line 73
    invoke-static {v2, v6}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 74
    .line 75
    .line 76
    const-string v4, "https:"

    .line 77
    .line 78
    invoke-static {v2}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 79
    .line 80
    .line 81
    move-result-object v2

    .line 82
    invoke-virtual {v4, v2}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 83
    .line 84
    .line 85
    move-result-object v2

    .line 86
    :cond_1
    :goto_0
    invoke-static {v2}, Laeib;->h(Ljava/lang/String;)Ladss;

    .line 87
    .line 88
    .line 89
    move-result-object v2

    .line 90
    iput-object v2, v1, Ladsy;->a:Ljava/lang/Object;

    .line 91
    .line 92
    iget-object v2, p1, Lqnu;->f:Lqns;

    .line 93
    .line 94
    invoke-virtual {v2}, Lqns;->toString()Ljava/lang/String;

    .line 95
    .line 96
    .line 97
    move-result-object v2

    .line 98
    const/4 v4, 0x0

    .line 99
    invoke-virtual {v1, v2, v4}, Ladsy;->d(Ljava/lang/String;Ladtb;)V

    .line 100
    .line 101
    .line 102
    iget-object v2, p1, Lqnu;->h:Lqnz;

    .line 103
    .line 104
    iget-object v2, v2, Lqnz;->w:Ljava/lang/String;

    .line 105
    .line 106
    const-class v4, Ljava/lang/Object;

    .line 107
    .line 108
    sget v5, Lacyy;->a:I

    .line 109
    .line 110
    new-instance v5, Lacyj;

    .line 111
    .line 112
    invoke-direct {v5, v4}, Lacyj;-><init>(Ljava/lang/Class;)V

    .line 113
    .line 114
    .line 115
    iget-object v4, v1, Ladsy;->e:Ljava/lang/Object;

    .line 116
    .line 117
    check-cast v4, Ladtl;

    .line 118
    .line 119
    invoke-virtual {v4, v5, v2}, Ladtl;->a(Laczr;Ljava/lang/Object;)Ladtl;

    .line 120
    .line 121
    .line 122
    move-result-object v2

    .line 123
    iput-object v2, v1, Ladsy;->e:Ljava/lang/Object;

    .line 124
    .line 125
    iget-object p1, p1, Lqnu;->d:Lxan;

    .line 126
    .line 127
    invoke-virtual {p1}, Lxan;->js()Lxaf;

    .line 128
    .line 129
    .line 130
    move-result-object v2

    .line 131
    invoke-virtual {v2}, Lxaf;->k()Lxfo;

    .line 132
    .line 133
    .line 134
    move-result-object v2

    .line 135
    :goto_1
    invoke-interface {v2}, Ljava/util/Iterator;->hasNext()Z

    .line 136
    .line 137
    .line 138
    move-result v4

    .line 139
    if-eqz v4, :cond_2

    .line 140
    .line 141
    invoke-interface {v2}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 142
    .line 143
    .line 144
    move-result-object v4

    .line 145
    check-cast v4, Ljava/util/Map$Entry;

    .line 146
    .line 147
    invoke-interface {v4}, Ljava/util/Map$Entry;->getKey()Ljava/lang/Object;

    .line 148
    .line 149
    .line 150
    move-result-object v5

    .line 151
    check-cast v5, Ljava/lang/String;

    .line 152
    .line 153
    invoke-interface {v4}, Ljava/util/Map$Entry;->getValue()Ljava/lang/Object;

    .line 154
    .line 155
    .line 156
    move-result-object v4

    .line 157
    check-cast v4, Ljava/lang/String;

    .line 158
    .line 159
    invoke-virtual {v1, v5, v4}, Ladsy;->a(Ljava/lang/String;Ljava/lang/String;)V

    .line 160
    .line 161
    .line 162
    goto :goto_1

    .line 163
    :cond_2
    invoke-virtual {p1, v0}, Lwze;->containsKey(Ljava/lang/Object;)Z

    .line 164
    .line 165
    .line 166
    move-result p1

    .line 167
    if-nez p1, :cond_3

    .line 168
    .line 169
    iget-object p1, p0, Lqon;->c:Lqnq;

    .line 170
    .line 171
    iget-object p1, p1, Lqnq;->a:Lj$/time/Duration;

    .line 172
    .line 173
    invoke-static {p1}, Lqnu;->r(Lj$/time/Duration;)Ljava/lang/String;

    .line 174
    .line 175
    .line 176
    move-result-object p1

    .line 177
    invoke-virtual {v1, v0, p1}, Ladsy;->a(Ljava/lang/String;Ljava/lang/String;)V

    .line 178
    .line 179
    .line 180
    :cond_3
    new-instance p1, Ladsz;

    .line 181
    .line 182
    invoke-direct {p1, v1}, Ladsz;-><init>(Ladsy;)V
    :try_end_1
    .catch Ljava/lang/IllegalArgumentException; {:try_start_1 .. :try_end_1} :catch_0

    .line 183
    .line 184
    .line 185
    new-instance v0, Lawc;

    .line 186
    .line 187
    const/16 v1, 0x9

    .line 188
    .line 189
    invoke-direct {v0, p0, v3, p1, v1}, Lawc;-><init>(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;I)V

    .line 190
    .line 191
    .line 192
    sget-object p0, Lorm;->a:Lxhg;

    .line 193
    .line 194
    invoke-static {v0}, Lbou;->C(Lbdk;)Lycb;

    .line 195
    .line 196
    .line 197
    move-result-object p0

    .line 198
    invoke-static {p0}, Lorm;->i(Lycb;)Lorm;

    .line 199
    .line 200
    .line 201
    move-result-object p0

    .line 202
    goto :goto_2

    .line 203
    :catch_0
    move-exception p0

    .line 204
    invoke-static {p0, v3}, Lqon;->b(Ljava/lang/Exception;Luhj;)Lqnx;

    .line 205
    .line 206
    .line 207
    move-result-object p0

    .line 208
    invoke-static {p0}, Lorm;->l(Ljava/lang/Object;)Lorm;

    .line 209
    .line 210
    .line 211
    move-result-object p0

    .line 212
    :goto_2
    return-object p0
.end method

.method public final d(Landroid/content/Context;Ljava/lang/String;Ljava/util/List;)Lacbh;
    .locals 0

    .line 1
    invoke-static {p1, p2, p3}, Lqon;->a(Landroid/content/Context;Ljava/lang/String;Ljava/util/List;)Lacbh;

    .line 2
    .line 3
    .line 4
    move-result-object p0

    .line 5
    return-object p0
.end method
