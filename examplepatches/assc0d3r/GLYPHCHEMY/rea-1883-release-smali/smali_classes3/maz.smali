.class public final Lmaz;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lufp;


# static fields
.field private static final a:Lxaf;


# instance fields
.field private final b:Llug;

.field private final c:Ljava/lang/String;

.field private final d:Z

.field private final e:Z

.field private final f:Llwj;


# direct methods
.method static constructor <clinit>()V
    .locals 2

    .line 1
    new-instance v0, Lxev;

    .line 2
    .line 3
    const-string v1, "app"

    .line 4
    .line 5
    invoke-direct {v0, v1}, Lxev;-><init>(Ljava/lang/Object;)V

    .line 6
    .line 7
    .line 8
    sput-object v0, Lmaz;->a:Lxaf;

    .line 9
    .line 10
    return-void
.end method

.method public constructor <init>(Llug;Ljava/lang/String;Llwj;ZZ)V
    .locals 0

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Lmaz;->b:Llug;

    .line 5
    .line 6
    iput-object p2, p0, Lmaz;->c:Ljava/lang/String;

    .line 7
    .line 8
    iput-object p3, p0, Lmaz;->f:Llwj;

    .line 9
    .line 10
    iput-boolean p4, p0, Lmaz;->d:Z

    .line 11
    .line 12
    iput-boolean p5, p0, Lmaz;->e:Z

    .line 13
    .line 14
    return-void
.end method


# virtual methods
.method public final a(Lzwa;Lzrj;Lxxl;)Lmbf;
    .locals 10

    .line 1
    const-string v1, "URI invalid: appId=%s, collectionUri=%s"

    .line 2
    .line 3
    iget-object v2, p1, Lzwa;->c:Ljava/lang/String;

    .line 4
    .line 5
    iget-object v0, p1, Lzwa;->b:Laavs;

    .line 6
    .line 7
    if-nez v0, :cond_0

    .line 8
    .line 9
    sget-object v0, Laavs;->a:Laavs;

    .line 10
    .line 11
    :cond_0
    move-object v5, v0

    .line 12
    iget-object p1, p1, Lzwa;->d:Laavs;

    .line 13
    .line 14
    if-nez p1, :cond_1

    .line 15
    .line 16
    sget-object p1, Laavs;->a:Laavs;

    .line 17
    .line 18
    :cond_1
    invoke-virtual {p1}, Laavp;->h()Laawg;

    .line 19
    .line 20
    .line 21
    move-result-object v6

    .line 22
    const/4 p1, 0x2

    .line 23
    const/4 v3, 0x1

    .line 24
    const/4 v4, 0x0

    .line 25
    :try_start_0
    new-instance v0, Ljava/net/URI;

    .line 26
    .line 27
    invoke-direct {v0, v2}, Ljava/net/URI;-><init>(Ljava/lang/String;)V
    :try_end_0
    .catch Ljava/net/URISyntaxException; {:try_start_0 .. :try_end_0} :catch_0

    .line 28
    .line 29
    .line 30
    invoke-virtual {v0}, Ljava/net/URI;->getScheme()Ljava/lang/String;

    .line 31
    .line 32
    .line 33
    move-result-object v7

    .line 34
    if-eqz v7, :cond_8

    .line 35
    .line 36
    sget-object v8, Lmaz;->a:Lxaf;

    .line 37
    .line 38
    invoke-virtual {v8, v7}, Lxaf;->contains(Ljava/lang/Object;)Z

    .line 39
    .line 40
    .line 41
    move-result v8

    .line 42
    if-eqz v8, :cond_8

    .line 43
    .line 44
    invoke-virtual {v0}, Ljava/net/URI;->getFragment()Ljava/lang/String;

    .line 45
    .line 46
    .line 47
    move-result-object v8

    .line 48
    if-nez v8, :cond_8

    .line 49
    .line 50
    invoke-virtual {v0}, Ljava/net/URI;->getQuery()Ljava/lang/String;

    .line 51
    .line 52
    .line 53
    move-result-object v8

    .line 54
    if-nez v8, :cond_8

    .line 55
    .line 56
    invoke-virtual {v0}, Ljava/net/URI;->getAuthority()Ljava/lang/String;

    .line 57
    .line 58
    .line 59
    move-result-object v1

    .line 60
    const-string v2, "app"

    .line 61
    .line 62
    invoke-virtual {v2, v7}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 63
    .line 64
    .line 65
    move-result v8

    .line 66
    if-eqz v8, :cond_2

    .line 67
    .line 68
    invoke-static {v1}, Lwcs;->bG(Ljava/lang/String;)Z

    .line 69
    .line 70
    .line 71
    move-result v8

    .line 72
    if-nez v8, :cond_2

    .line 73
    .line 74
    iget-object v8, p0, Lmaz;->c:Ljava/lang/String;

    .line 75
    .line 76
    invoke-virtual {v8, v1}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 77
    .line 78
    .line 79
    move-result v9

    .line 80
    if-nez v9, :cond_2

    .line 81
    .line 82
    iget-object p0, p0, Lmaz;->b:Llug;

    .line 83
    .line 84
    sget-object p2, Lufj;->F:Lufj;

    .line 85
    .line 86
    invoke-interface {p0, p2, v8}, Llug;->g(Lufj;Ljava/lang/String;)V

    .line 87
    .line 88
    .line 89
    new-instance p0, Lufo;

    .line 90
    .line 91
    new-array p1, p1, [Ljava/lang/Object;

    .line 92
    .line 93
    aput-object v1, p1, v4

    .line 94
    .line 95
    aput-object v8, p1, v3

    .line 96
    .line 97
    const-string p2, "collection_uri authority segment mismatches training task\'s app: %s vs %s"

    .line 98
    .line 99
    invoke-static {p2, p1}, Ljava/lang/String;->format(Ljava/lang/String;[Ljava/lang/Object;)Ljava/lang/String;

    .line 100
    .line 101
    .line 102
    move-result-object p1

    .line 103
    invoke-direct {p0, p1}, Lufo;-><init>(Ljava/lang/String;)V

    .line 104
    .line 105
    .line 106
    throw p0

    .line 107
    :cond_2
    invoke-virtual {v0}, Ljava/net/URI;->getRawPath()Ljava/lang/String;

    .line 108
    .line 109
    .line 110
    move-result-object p1

    .line 111
    invoke-virtual {v2, v7}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 112
    .line 113
    .line 114
    move-result v0

    .line 115
    if-eqz v0, :cond_7

    .line 116
    .line 117
    iget-object v0, p0, Lmaz;->b:Llug;

    .line 118
    .line 119
    iget-object v1, p0, Lmaz;->c:Ljava/lang/String;

    .line 120
    .line 121
    sget-object v2, Lufj;->H:Lufj;

    .line 122
    .line 123
    invoke-interface {v0, v2, v1}, Llug;->g(Lufj;Ljava/lang/String;)V

    .line 124
    .line 125
    .line 126
    iget-boolean v2, p0, Lmaz;->d:Z

    .line 127
    .line 128
    if-eqz v2, :cond_3

    .line 129
    .line 130
    iget-boolean v2, p0, Lmaz;->e:Z

    .line 131
    .line 132
    if-nez v2, :cond_4

    .line 133
    .line 134
    :cond_3
    move v3, v4

    .line 135
    :cond_4
    const-string v2, "com.google.android.gms"

    .line 136
    .line 137
    invoke-static {v1, v2}, Lj$/util/Objects;->equals(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 138
    .line 139
    .line 140
    move-result v1

    .line 141
    if-eqz v1, :cond_6

    .line 142
    .line 143
    if-nez v3, :cond_6

    .line 144
    .line 145
    invoke-static {p1}, Lmbg;->d(Ljava/lang/String;)Ljava/lang/String;

    .line 146
    .line 147
    .line 148
    move-result-object v8

    .line 149
    const/4 v1, 0x0

    .line 150
    if-eqz v8, :cond_5

    .line 151
    .line 152
    sget-object v2, Lufj;->eH:Lufj;

    .line 153
    .line 154
    check-cast v0, Llul;

    .line 155
    .line 156
    invoke-virtual {v0, v2, v1}, Llul;->g(Lufj;Ljava/lang/String;)V

    .line 157
    .line 158
    .line 159
    iget-object v3, p0, Lmaz;->f:Llwj;

    .line 160
    .line 161
    move-object v4, p1

    .line 162
    move-object v9, p2

    .line 163
    move-object v7, p3

    .line 164
    invoke-virtual/range {v3 .. v9}, Llwj;->a(Ljava/lang/String;Laavs;Laawg;Lxxl;Ljava/lang/String;Lzrj;)Lmbf;

    .line 165
    .line 166
    .line 167
    move-result-object p0

    .line 168
    goto :goto_0

    .line 169
    :cond_5
    move-object v4, p1

    .line 170
    sget-object p0, Lufj;->eG:Lufj;

    .line 171
    .line 172
    check-cast v0, Llul;

    .line 173
    .line 174
    invoke-virtual {v0, p0, v1}, Llul;->g(Lufj;Ljava/lang/String;)V

    .line 175
    .line 176
    .line 177
    invoke-static {v4}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 178
    .line 179
    .line 180
    move-result-object p0

    .line 181
    new-instance p1, Lufo;

    .line 182
    .line 183
    const-string p2, "invalid collection for GMS Core hosted example store, must match /<module name>/<collection name>: "

    .line 184
    .line 185
    invoke-virtual {p2, p0}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 186
    .line 187
    .line 188
    move-result-object p0

    .line 189
    invoke-direct {p1, p0}, Lufo;-><init>(Ljava/lang/String;)V

    .line 190
    .line 191
    .line 192
    throw p1

    .line 193
    :cond_6
    move-object v4, p1

    .line 194
    move-object v9, p2

    .line 195
    move-object v7, p3

    .line 196
    iget-object v3, p0, Lmaz;->f:Llwj;

    .line 197
    .line 198
    const/4 v8, 0x0

    .line 199
    invoke-virtual/range {v3 .. v9}, Llwj;->a(Ljava/lang/String;Laavs;Laawg;Lxxl;Ljava/lang/String;Lzrj;)Lmbf;

    .line 200
    .line 201
    .line 202
    move-result-object p0

    .line 203
    :goto_0
    return-object p0

    .line 204
    :cond_7
    const-string p0, "Unexpected scheme: "

    .line 205
    .line 206
    invoke-virtual {p0, v7}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 207
    .line 208
    .line 209
    move-result-object p0

    .line 210
    new-instance p1, Ljava/lang/RuntimeException;

    .line 211
    .line 212
    invoke-direct {p1, p0}, Ljava/lang/RuntimeException;-><init>(Ljava/lang/String;)V

    .line 213
    .line 214
    .line 215
    throw p1

    .line 216
    :cond_8
    iget-object p2, p0, Lmaz;->b:Llug;

    .line 217
    .line 218
    iget-object p0, p0, Lmaz;->c:Ljava/lang/String;

    .line 219
    .line 220
    sget-object p3, Lufj;->L:Lufj;

    .line 221
    .line 222
    invoke-interface {p2, p3, p0}, Llug;->g(Lufj;Ljava/lang/String;)V

    .line 223
    .line 224
    .line 225
    new-instance p2, Lufo;

    .line 226
    .line 227
    new-array p1, p1, [Ljava/lang/Object;

    .line 228
    .line 229
    aput-object p0, p1, v4

    .line 230
    .line 231
    aput-object v2, p1, v3

    .line 232
    .line 233
    invoke-static {v1, p1}, Ljava/lang/String;->format(Ljava/lang/String;[Ljava/lang/Object;)Ljava/lang/String;

    .line 234
    .line 235
    .line 236
    move-result-object p0

    .line 237
    invoke-direct {p2, p0}, Lufo;-><init>(Ljava/lang/String;)V

    .line 238
    .line 239
    .line 240
    throw p2

    .line 241
    :catch_0
    move-exception v0

    .line 242
    move-object p2, v0

    .line 243
    iget-object p3, p0, Lmaz;->b:Llug;

    .line 244
    .line 245
    iget-object p0, p0, Lmaz;->c:Ljava/lang/String;

    .line 246
    .line 247
    sget-object v0, Lufj;->L:Lufj;

    .line 248
    .line 249
    invoke-interface {p3, v0, p0}, Llug;->g(Lufj;Ljava/lang/String;)V

    .line 250
    .line 251
    .line 252
    new-instance p3, Lufo;

    .line 253
    .line 254
    new-array p1, p1, [Ljava/lang/Object;

    .line 255
    .line 256
    aput-object p0, p1, v4

    .line 257
    .line 258
    aput-object v2, p1, v3

    .line 259
    .line 260
    invoke-static {v1, p1}, Ljava/lang/String;->format(Ljava/lang/String;[Ljava/lang/Object;)Ljava/lang/String;

    .line 261
    .line 262
    .line 263
    move-result-object p0

    .line 264
    invoke-direct {p3, p0, p2}, Lufo;-><init>(Ljava/lang/String;Ljava/lang/Throwable;)V

    .line 265
    .line 266
    .line 267
    throw p3
.end method
