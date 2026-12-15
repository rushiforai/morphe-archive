.class public final synthetic Lcxg;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Ljava/lang/Runnable;


# instance fields
.field private final synthetic $cid:I

.field public final synthetic a:Ljava/lang/Object;

.field public final synthetic b:Ljava/lang/Object;

.field public final synthetic c:Ljava/lang/Object;

.field public final synthetic d:Ljava/lang/Object;


# direct methods
.method public synthetic constructor <init>(Lacej;Ljava/util/ArrayList;Lacdg;Ljava/util/ArrayList;I)V
    .locals 0

    .line 20
    iput p5, p0, Lcxg;->$cid:I

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iput-object p1, p0, Lcxg;->a:Ljava/lang/Object;

    iput-object p2, p0, Lcxg;->b:Ljava/lang/Object;

    iput-object p3, p0, Lcxg;->d:Ljava/lang/Object;

    iput-object p4, p0, Lcxg;->c:Ljava/lang/Object;

    return-void
.end method

.method public constructor <init>(Lacic;Lacdg;Lachc;Lacca;I)V
    .locals 0

    .line 1
    iput p5, p0, Lcxg;->$cid:I

    .line 2
    .line 3
    iput-object p2, p0, Lcxg;->a:Ljava/lang/Object;

    .line 4
    .line 5
    iput-object p3, p0, Lcxg;->b:Ljava/lang/Object;

    .line 6
    .line 7
    iput-object p4, p0, Lcxg;->d:Ljava/lang/Object;

    .line 8
    .line 9
    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 10
    .line 11
    .line 12
    iput-object p1, p0, Lcxg;->c:Ljava/lang/Object;

    .line 13
    .line 14
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 15
    .line 16
    .line 17
    return-void
.end method

.method public constructor <init>(Lacnk;Lacdg;Lachc;Lacca;I)V
    .locals 0

    .line 21
    iput p5, p0, Lcxg;->$cid:I

    iput-object p2, p0, Lcxg;->a:Ljava/lang/Object;

    iput-object p3, p0, Lcxg;->b:Ljava/lang/Object;

    iput-object p4, p0, Lcxg;->d:Ljava/lang/Object;

    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    iput-object p1, p0, Lcxg;->c:Ljava/lang/Object;

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    return-void
.end method

.method public synthetic constructor <init>(Landroidx/work/impl/WorkDatabase;Ldaz;Ljava/util/List;Lcvf;I)V
    .locals 0

    .line 18
    iput p5, p0, Lcxg;->$cid:I

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iput-object p1, p0, Lcxg;->a:Ljava/lang/Object;

    iput-object p2, p0, Lcxg;->b:Ljava/lang/Object;

    iput-object p3, p0, Lcxg;->c:Ljava/lang/Object;

    iput-object p4, p0, Lcxg;->d:Ljava/lang/Object;

    return-void
.end method

.method public synthetic constructor <init>(Ljava/lang/String;Lacxh;Lcdr;Lbdi;I)V
    .locals 0

    .line 19
    iput p5, p0, Lcxg;->$cid:I

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iput-object p1, p0, Lcxg;->b:Ljava/lang/Object;

    iput-object p2, p0, Lcxg;->c:Ljava/lang/Object;

    iput-object p3, p0, Lcxg;->a:Ljava/lang/Object;

    iput-object p4, p0, Lcxg;->d:Ljava/lang/Object;

    return-void
.end method


# virtual methods
.method public final run()V
    .locals 9

    .line 1
    iget v0, p0, Lcxg;->$cid:I

    .line 2
    .line 3
    const/4 v1, 0x0

    .line 4
    if-eqz v0, :cond_7

    .line 5
    .line 6
    const/4 v2, 0x1

    .line 7
    if-eq v0, v2, :cond_4

    .line 8
    .line 9
    const/4 v3, 0x2

    .line 10
    if-eq v0, v3, :cond_1

    .line 11
    .line 12
    const/4 v1, 0x3

    .line 13
    if-eq v0, v1, :cond_0

    .line 14
    .line 15
    iget-object v0, p0, Lcxg;->c:Ljava/lang/Object;

    .line 16
    .line 17
    check-cast v0, Lacnk;

    .line 18
    .line 19
    iput-boolean v2, v0, Lacnk;->A:Z

    .line 20
    .line 21
    iget-object v1, p0, Lcxg;->d:Ljava/lang/Object;

    .line 22
    .line 23
    iget-object v2, p0, Lcxg;->b:Ljava/lang/Object;

    .line 24
    .line 25
    iget-object p0, p0, Lcxg;->a:Ljava/lang/Object;

    .line 26
    .line 27
    iget-object v0, v0, Lacnk;->w:Lachd;

    .line 28
    .line 29
    check-cast p0, Lacdg;

    .line 30
    .line 31
    check-cast v2, Lachc;

    .line 32
    .line 33
    check-cast v1, Lacca;

    .line 34
    .line 35
    invoke-interface {v0, p0, v2, v1}, Lachd;->a(Lacdg;Lachc;Lacca;)V

    .line 36
    .line 37
    .line 38
    return-void

    .line 39
    :cond_0
    iget-object v0, p0, Lcxg;->d:Ljava/lang/Object;

    .line 40
    .line 41
    iget-object v1, p0, Lcxg;->b:Ljava/lang/Object;

    .line 42
    .line 43
    iget-object v2, p0, Lcxg;->a:Ljava/lang/Object;

    .line 44
    .line 45
    iget-object p0, p0, Lcxg;->c:Ljava/lang/Object;

    .line 46
    .line 47
    check-cast p0, Lacic;

    .line 48
    .line 49
    iget-object p0, p0, Lacic;->a:Lachd;

    .line 50
    .line 51
    check-cast v2, Lacdg;

    .line 52
    .line 53
    check-cast v1, Lachc;

    .line 54
    .line 55
    check-cast v0, Lacca;

    .line 56
    .line 57
    invoke-interface {p0, v2, v1, v0}, Lachd;->a(Lacdg;Lachc;Lacca;)V

    .line 58
    .line 59
    .line 60
    return-void

    .line 61
    :cond_1
    iget-object v0, p0, Lcxg;->b:Ljava/lang/Object;

    .line 62
    .line 63
    iget-object v2, p0, Lcxg;->d:Ljava/lang/Object;

    .line 64
    .line 65
    iget-object v3, p0, Lcxg;->a:Ljava/lang/Object;

    .line 66
    .line 67
    invoke-interface {v0}, Ljava/util/List;->size()I

    .line 68
    .line 69
    .line 70
    move-result v4

    .line 71
    move v5, v1

    .line 72
    :goto_0
    if-ge v5, v4, :cond_2

    .line 73
    .line 74
    invoke-interface {v0, v5}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 75
    .line 76
    .line 77
    move-result-object v6

    .line 78
    check-cast v6, Laceq;

    .line 79
    .line 80
    monitor-enter v6

    .line 81
    :try_start_0
    move-object v7, v2

    .line 82
    check-cast v7, Lacdg;

    .line 83
    .line 84
    move-object v8, v2

    .line 85
    check-cast v8, Lacdg;

    .line 86
    .line 87
    invoke-virtual {v6, v7, v8, v1}, Laceq;->h(Lacdg;Lacdg;Z)V

    .line 88
    .line 89
    .line 90
    monitor-exit v6

    .line 91
    add-int/lit8 v5, v5, 0x1

    .line 92
    .line 93
    goto :goto_0

    .line 94
    :goto_1
    monitor-exit v6
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 95
    throw p0

    .line 96
    :catchall_0
    move-exception p0

    .line 97
    goto :goto_1

    .line 98
    :cond_2
    iget-object p0, p0, Lcxg;->c:Ljava/lang/Object;

    .line 99
    .line 100
    invoke-interface {p0}, Ljava/util/List;->size()I

    .line 101
    .line 102
    .line 103
    move-result v0

    .line 104
    move v2, v1

    .line 105
    :goto_2
    if-ge v2, v0, :cond_3

    .line 106
    .line 107
    invoke-interface {p0, v2}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 108
    .line 109
    .line 110
    move-result-object v4

    .line 111
    check-cast v4, Ljava/util/concurrent/Future;

    .line 112
    .line 113
    invoke-interface {v4, v1}, Ljava/util/concurrent/Future;->cancel(Z)Z

    .line 114
    .line 115
    .line 116
    add-int/lit8 v2, v2, 0x1

    .line 117
    .line 118
    goto :goto_2

    .line 119
    :cond_3
    monitor-enter v3

    .line 120
    :try_start_1
    move-object p0, v3

    .line 121
    check-cast p0, Lacej;

    .line 122
    .line 123
    invoke-virtual {p0}, Lacej;->k()V

    .line 124
    .line 125
    .line 126
    monitor-exit v3
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_1

    .line 127
    check-cast v3, Lacej;

    .line 128
    .line 129
    invoke-virtual {v3}, Lacej;->p()V

    .line 130
    .line 131
    .line 132
    return-void

    .line 133
    :goto_3
    :try_start_2
    monitor-exit v3
    :try_end_2
    .catchall {:try_start_2 .. :try_end_2} :catchall_1

    .line 134
    throw p0

    .line 135
    :catchall_1
    move-exception p0

    .line 136
    goto :goto_3

    .line 137
    :cond_4
    iget-object v0, p0, Lcxg;->d:Ljava/lang/Object;

    .line 138
    .line 139
    iget-object v1, p0, Lcxg;->a:Ljava/lang/Object;

    .line 140
    .line 141
    iget-object v2, p0, Lcxg;->c:Ljava/lang/Object;

    .line 142
    .line 143
    iget-object p0, p0, Lcxg;->b:Ljava/lang/Object;

    .line 144
    .line 145
    invoke-static {}, Lcii;->y()Z

    .line 146
    .line 147
    .line 148
    move-result v3

    .line 149
    if-eqz v3, :cond_5

    .line 150
    .line 151
    :try_start_3
    check-cast p0, Ljava/lang/String;

    .line 152
    .line 153
    invoke-static {p0}, Lcii;->z(Ljava/lang/String;)Ljava/lang/String;

    .line 154
    .line 155
    .line 156
    move-result-object p0

    .line 157
    invoke-static {p0}, Landroid/os/Trace;->beginSection(Ljava/lang/String;)V
    :try_end_3
    .catchall {:try_start_3 .. :try_end_3} :catchall_3

    .line 158
    .line 159
    .line 160
    :cond_5
    :try_start_4
    invoke-interface {v2}, Lacxh;->a()Ljava/lang/Object;

    .line 161
    .line 162
    .line 163
    sget-object p0, Lcwd;->a:Lcwc;

    .line 164
    .line 165
    move-object v2, v1

    .line 166
    check-cast v2, Lcdr;

    .line 167
    .line 168
    invoke-virtual {v2, p0}, Lcdr;->k(Ljava/lang/Object;)V

    .line 169
    .line 170
    .line 171
    move-object v2, v0

    .line 172
    check-cast v2, Lbdi;

    .line 173
    .line 174
    invoke-virtual {v2, p0}, Lbdi;->b(Ljava/lang/Object;)Z
    :try_end_4
    .catchall {:try_start_4 .. :try_end_4} :catchall_2

    .line 175
    .line 176
    .line 177
    goto :goto_4

    .line 178
    :catchall_2
    move-exception p0

    .line 179
    :try_start_5
    new-instance v2, Lcwa;

    .line 180
    .line 181
    invoke-direct {v2, p0}, Lcwa;-><init>(Ljava/lang/Throwable;)V

    .line 182
    .line 183
    .line 184
    check-cast v1, Lcdr;

    .line 185
    .line 186
    invoke-virtual {v1, v2}, Lcdr;->k(Ljava/lang/Object;)V

    .line 187
    .line 188
    .line 189
    check-cast v0, Lbdi;

    .line 190
    .line 191
    invoke-virtual {v0, p0}, Lbdi;->d(Ljava/lang/Throwable;)Z
    :try_end_5
    .catchall {:try_start_5 .. :try_end_5} :catchall_3

    .line 192
    .line 193
    .line 194
    :goto_4
    if-eqz v3, :cond_9

    .line 195
    .line 196
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 197
    .line 198
    .line 199
    goto :goto_6

    .line 200
    :catchall_3
    move-exception p0

    .line 201
    if-eqz v3, :cond_6

    .line 202
    .line 203
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 204
    .line 205
    .line 206
    :cond_6
    throw p0

    .line 207
    :cond_7
    iget-object v0, p0, Lcxg;->b:Ljava/lang/Object;

    .line 208
    .line 209
    iget-object v2, p0, Lcxg;->a:Ljava/lang/Object;

    .line 210
    .line 211
    sget v3, Lcxh;->a:I

    .line 212
    .line 213
    check-cast v2, Landroidx/work/impl/WorkDatabase;

    .line 214
    .line 215
    invoke-virtual {v2}, Landroidx/work/impl/WorkDatabase;->E()Ldbh;

    .line 216
    .line 217
    .line 218
    move-result-object v3

    .line 219
    check-cast v0, Ldaz;

    .line 220
    .line 221
    iget-object v0, v0, Ldaz;->a:Ljava/lang/String;

    .line 222
    .line 223
    invoke-interface {v3, v0}, Ldbh;->t(Ljava/lang/String;)Z

    .line 224
    .line 225
    .line 226
    move-result v3

    .line 227
    if-nez v3, :cond_9

    .line 228
    .line 229
    iget-object v3, p0, Lcxg;->c:Ljava/lang/Object;

    .line 230
    .line 231
    move-object v4, v3

    .line 232
    check-cast v4, Lacvd;

    .line 233
    .line 234
    invoke-virtual {v4, v1}, Lacvd;->listIterator(I)Ljava/util/ListIterator;

    .line 235
    .line 236
    .line 237
    move-result-object v1

    .line 238
    :goto_5
    invoke-interface {v1}, Ljava/util/Iterator;->hasNext()Z

    .line 239
    .line 240
    .line 241
    move-result v4

    .line 242
    if-eqz v4, :cond_8

    .line 243
    .line 244
    invoke-interface {v1}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 245
    .line 246
    .line 247
    move-result-object v4

    .line 248
    check-cast v4, Lcxe;

    .line 249
    .line 250
    invoke-interface {v4, v0}, Lcxe;->b(Ljava/lang/String;)V

    .line 251
    .line 252
    .line 253
    goto :goto_5

    .line 254
    :cond_8
    iget-object p0, p0, Lcxg;->d:Ljava/lang/Object;

    .line 255
    .line 256
    check-cast p0, Lcvf;

    .line 257
    .line 258
    invoke-static {p0, v2, v3}, Lcxh;->a(Lcvf;Landroidx/work/impl/WorkDatabase;Ljava/util/List;)V

    .line 259
    .line 260
    .line 261
    :cond_9
    :goto_6
    return-void
.end method
