.class public final Lryn;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lryu;


# static fields
.field private static final a:Lxhg;


# instance fields
.field private final b:Ljava/lang/String;

.field private c:Lscx;

.field private final d:Lrym;

.field private final e:Lscn;


# direct methods
.method static constructor <clinit>()V
    .locals 1

    .line 1
    const-string v0, "com/google/android/libraries/inputmethod/trainingcache/conversation/ByConversationIterator"

    .line 2
    .line 3
    invoke-static {v0}, Lxhg;->i(Ljava/lang/String;)Lxhg;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    sput-object v0, Lryn;->a:Lxhg;

    .line 8
    .line 9
    return-void
.end method

.method public constructor <init>(Lrdg;Lscn;Lrym;)V
    .locals 7

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    iput-object p2, p0, Lryn;->e:Lscn;

    .line 5
    .line 6
    iput-object p3, p0, Lryn;->d:Lrym;

    .line 7
    .line 8
    iget-object v0, p3, Lrym;->a:Ljava/lang/String;

    .line 9
    .line 10
    const-string v1, ""

    .line 11
    .line 12
    invoke-static {v0, v1}, Lj$/util/Objects;->requireNonNullElse(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 13
    .line 14
    .line 15
    move-result-object v0

    .line 16
    check-cast v0, Ljava/lang/String;

    .line 17
    .line 18
    iput-object v0, p0, Lryn;->b:Ljava/lang/String;

    .line 19
    .line 20
    invoke-static {}, Lrea;->a()Laalq;

    .line 21
    .line 22
    .line 23
    move-result-object v0

    .line 24
    iget-object v2, p3, Lrym;->a:Ljava/lang/String;

    .line 25
    .line 26
    const/4 v3, 0x1

    .line 27
    if-eqz v2, :cond_2

    .line 28
    .line 29
    sget-object v4, Lsan;->a:Lsan;

    .line 30
    .line 31
    const-string v5, "conversation_id"

    .line 32
    .line 33
    invoke-interface {v4, v5}, Lrde;->c(Ljava/lang/String;)Laayc;

    .line 34
    .line 35
    .line 36
    move-result-object v4

    .line 37
    sget-object v6, Laayc;->g:Laayc;

    .line 38
    .line 39
    invoke-static {v4, v6}, Lj$/util/Objects;->equals(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 40
    .line 41
    .line 42
    move-result v4

    .line 43
    if-nez v4, :cond_0

    .line 44
    .line 45
    sget-object p1, Lryn;->a:Lxhg;

    .line 46
    .line 47
    invoke-virtual {p1}, Lxgw;->d()Lxhu;

    .line 48
    .line 49
    .line 50
    move-result-object p1

    .line 51
    check-cast p1, Lxhd;

    .line 52
    .line 53
    const/16 p2, 0xbf

    .line 54
    .line 55
    const-string p3, "ByConversationIterator.java"

    .line 56
    .line 57
    const-string v0, "com/google/android/libraries/inputmethod/trainingcache/conversation/ByConversationIterator"

    .line 58
    .line 59
    const-string v1, "getSessionIteratorByConversationId"

    .line 60
    .line 61
    invoke-interface {p1, v0, v1, p2, p3}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 62
    .line 63
    .line 64
    move-result-object p1

    .line 65
    check-cast p1, Lxhd;

    .line 66
    .line 67
    const-string p2, "Table %s does not support conversation id query."

    .line 68
    .line 69
    const-string p3, "session"

    .line 70
    .line 71
    invoke-interface {p1, p2, p3}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 72
    .line 73
    .line 74
    new-instance p1, Lsch;

    .line 75
    .line 76
    invoke-direct {p1}, Ljava/lang/Object;-><init>()V

    .line 77
    .line 78
    .line 79
    goto/16 :goto_1

    .line 80
    .line 81
    :cond_0
    invoke-virtual {v2}, Ljava/lang/String;->isEmpty()Z

    .line 82
    .line 83
    .line 84
    move-result v4

    .line 85
    if-eqz v4, :cond_1

    .line 86
    .line 87
    new-array v2, v3, [Laalq;

    .line 88
    .line 89
    const/4 v4, 0x2

    .line 90
    new-array v4, v4, [Ljava/lang/Object;

    .line 91
    .line 92
    const/4 v6, 0x0

    .line 93
    aput-object v5, v4, v6

    .line 94
    .line 95
    aput-object v5, v4, v3

    .line 96
    .line 97
    const-string v5, "(%s IS NULL OR %s=?)"

    .line 98
    .line 99
    invoke-static {v5, v4}, Ljava/lang/String;->format(Ljava/lang/String;[Ljava/lang/Object;)Ljava/lang/String;

    .line 100
    .line 101
    .line 102
    move-result-object v4

    .line 103
    filled-new-array {v1}, [Ljava/lang/String;

    .line 104
    .line 105
    .line 106
    move-result-object v1

    .line 107
    new-instance v5, Laalq;

    .line 108
    .line 109
    invoke-direct {v5, v4, v1}, Laalq;-><init>(Ljava/lang/String;[Ljava/lang/String;)V

    .line 110
    .line 111
    .line 112
    aput-object v5, v2, v6

    .line 113
    .line 114
    invoke-virtual {v0, v2}, Laalq;->w([Laalq;)V

    .line 115
    .line 116
    .line 117
    goto :goto_0

    .line 118
    :cond_1
    sget-object v1, Lrdz;->a:Lrdz;

    .line 119
    .line 120
    filled-new-array {v2}, [Ljava/lang/String;

    .line 121
    .line 122
    .line 123
    move-result-object v2

    .line 124
    invoke-virtual {v0, v5, v1, v2}, Laalq;->l(Ljava/lang/String;Lrdz;[Ljava/lang/String;)V

    .line 125
    .line 126
    .line 127
    :cond_2
    :goto_0
    iget-object v1, p3, Lrym;->b:Ljava/lang/String;

    .line 128
    .line 129
    invoke-virtual {v1}, Ljava/lang/String;->isEmpty()Z

    .line 130
    .line 131
    .line 132
    move-result v1

    .line 133
    const-string v2, "package_name"

    .line 134
    .line 135
    if-nez v1, :cond_3

    .line 136
    .line 137
    sget-object v1, Lsan;->a:Lsan;

    .line 138
    .line 139
    invoke-interface {v1, v2}, Lrde;->c(Ljava/lang/String;)Laayc;

    .line 140
    .line 141
    .line 142
    move-result-object v1

    .line 143
    sget-object v4, Laayc;->g:Laayc;

    .line 144
    .line 145
    invoke-static {v1, v4}, Lj$/util/Objects;->equals(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 146
    .line 147
    .line 148
    move-result v1

    .line 149
    if-eqz v1, :cond_3

    .line 150
    .line 151
    sget-object v1, Lrdz;->a:Lrdz;

    .line 152
    .line 153
    iget-object v4, p3, Lrym;->b:Ljava/lang/String;

    .line 154
    .line 155
    filled-new-array {v4}, [Ljava/lang/String;

    .line 156
    .line 157
    .line 158
    move-result-object v4

    .line 159
    invoke-virtual {v0, v2, v1, v4}, Laalq;->l(Ljava/lang/String;Lrdz;[Ljava/lang/String;)V

    .line 160
    .line 161
    .line 162
    :cond_3
    iget-object v1, p3, Lrym;->f:Lj$/util/Optional;

    .line 163
    .line 164
    invoke-virtual {v1}, Lj$/util/Optional;->isPresent()Z

    .line 165
    .line 166
    .line 167
    move-result v1

    .line 168
    if-eqz v1, :cond_4

    .line 169
    .line 170
    sget-object v1, Lrdz;->d:Lrdz;

    .line 171
    .line 172
    iget-object v4, p3, Lrym;->f:Lj$/util/Optional;

    .line 173
    .line 174
    invoke-virtual {v4}, Lj$/util/Optional;->get()Ljava/lang/Object;

    .line 175
    .line 176
    .line 177
    move-result-object v4

    .line 178
    check-cast v4, Lj$/time/Instant;

    .line 179
    .line 180
    invoke-virtual {v4}, Lj$/time/Instant;->toEpochMilli()J

    .line 181
    .line 182
    .line 183
    move-result-wide v4

    .line 184
    invoke-static {v4, v5}, Ljava/lang/String;->valueOf(J)Ljava/lang/String;

    .line 185
    .line 186
    .line 187
    move-result-object v4

    .line 188
    filled-new-array {v4}, [Ljava/lang/String;

    .line 189
    .line 190
    .line 191
    move-result-object v4

    .line 192
    const-string v5, "_timestamp_"

    .line 193
    .line 194
    invoke-virtual {v0, v5, v1, v4}, Laalq;->l(Ljava/lang/String;Lrdz;[Ljava/lang/String;)V

    .line 195
    .line 196
    .line 197
    :cond_4
    sget-object v1, Lsan;->a:Lsan;

    .line 198
    .line 199
    invoke-interface {v1, v2}, Lrde;->c(Ljava/lang/String;)Laayc;

    .line 200
    .line 201
    .line 202
    move-result-object v1

    .line 203
    sget-object v4, Laayc;->g:Laayc;

    .line 204
    .line 205
    invoke-static {v1, v4}, Lj$/util/Objects;->equals(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 206
    .line 207
    .line 208
    move-result v1

    .line 209
    if-eqz v1, :cond_5

    .line 210
    .line 211
    sget-object v1, Lrdz;->k:Lrdz;

    .line 212
    .line 213
    const-string v4, "com.google.android.inputmethod.latin%"

    .line 214
    .line 215
    filled-new-array {v4}, [Ljava/lang/String;

    .line 216
    .line 217
    .line 218
    move-result-object v4

    .line 219
    invoke-virtual {v0, v2, v1, v4}, Laalq;->l(Ljava/lang/String;Lrdz;[Ljava/lang/String;)V

    .line 220
    .line 221
    .line 222
    :cond_5
    invoke-virtual {v0, v3}, Laalq;->j(Z)V

    .line 223
    .line 224
    .line 225
    iget-wide v1, p3, Lrym;->c:J

    .line 226
    .line 227
    long-to-int p3, v1

    .line 228
    invoke-virtual {v0, p3}, Laalq;->i(I)V

    .line 229
    .line 230
    .line 231
    new-instance p3, Lrea;

    .line 232
    .line 233
    invoke-direct {p3, v0}, Lrea;-><init>(Laalq;)V

    .line 234
    .line 235
    .line 236
    invoke-virtual {p2, p1, p3}, Lscn;->f(Lrdg;Lrea;)Lscx;

    .line 237
    .line 238
    .line 239
    move-result-object p1

    .line 240
    :goto_1
    iput-object p1, p0, Lryn;->c:Lscx;

    .line 241
    .line 242
    return-void
.end method


# virtual methods
.method public final a()Lryq;
    .locals 7

    .line 1
    iget-object v0, p0, Lryn;->e:Lscn;

    .line 2
    .line 3
    if-nez v0, :cond_0

    .line 4
    .line 5
    sget-object p0, Lryn;->a:Lxhg;

    .line 6
    .line 7
    invoke-virtual {p0}, Lxgw;->d()Lxhu;

    .line 8
    .line 9
    .line 10
    move-result-object p0

    .line 11
    check-cast p0, Lxhd;

    .line 12
    .line 13
    const/16 v0, 0x6c

    .line 14
    .line 15
    const-string v1, "ByConversationIterator.java"

    .line 16
    .line 17
    const-string v2, "com/google/android/libraries/inputmethod/trainingcache/conversation/ByConversationIterator"

    .line 18
    .line 19
    const-string v3, "next"

    .line 20
    .line 21
    invoke-interface {p0, v2, v3, v0, v1}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 22
    .line 23
    .line 24
    move-result-object p0

    .line 25
    check-cast p0, Lxhd;

    .line 26
    .line 27
    const-string v0, "Storage reader is null, conversation iterator is already closed."

    .line 28
    .line 29
    invoke-interface {p0, v0}, Lxhd;->t(Ljava/lang/String;)V

    .line 30
    .line 31
    .line 32
    new-instance p0, Lryq;

    .line 33
    .line 34
    const-string v0, ""

    .line 35
    .line 36
    sget-object v1, Lxed;->a:Lwyx;

    .line 37
    .line 38
    invoke-direct {p0, v0, v1}, Lryq;-><init>(Ljava/lang/String;Lwyx;)V

    .line 39
    .line 40
    .line 41
    return-object p0

    .line 42
    :cond_0
    new-instance v1, Ljava/util/ArrayList;

    .line 43
    .line 44
    invoke-direct {v1}, Ljava/util/ArrayList;-><init>()V

    .line 45
    .line 46
    .line 47
    new-instance v2, Ljava/util/ArrayList;

    .line 48
    .line 49
    invoke-direct {v2}, Ljava/util/ArrayList;-><init>()V

    .line 50
    .line 51
    .line 52
    :goto_0
    iget-object v3, p0, Lryn;->c:Lscx;

    .line 53
    .line 54
    if-eqz v3, :cond_1

    .line 55
    .line 56
    invoke-interface {v3}, Lscx;->hasNext()Z

    .line 57
    .line 58
    .line 59
    move-result v3

    .line 60
    if-eqz v3, :cond_1

    .line 61
    .line 62
    iget-object v3, p0, Lryn;->c:Lscx;

    .line 63
    .line 64
    invoke-interface {v3}, Lscx;->next()Ljava/lang/Object;

    .line 65
    .line 66
    .line 67
    move-result-object v3

    .line 68
    invoke-interface {v2, v3}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 69
    .line 70
    .line 71
    goto :goto_0

    .line 72
    :cond_1
    invoke-static {v2}, Lryp;->b(Ljava/util/List;)Ljava/util/List;

    .line 73
    .line 74
    .line 75
    move-result-object v2

    .line 76
    invoke-interface {v2}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 77
    .line 78
    .line 79
    move-result-object v2

    .line 80
    :goto_1
    invoke-interface {v2}, Ljava/util/Iterator;->hasNext()Z

    .line 81
    .line 82
    .line 83
    move-result v3

    .line 84
    if-eqz v3, :cond_3

    .line 85
    .line 86
    invoke-interface {v2}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 87
    .line 88
    .line 89
    move-result-object v3

    .line 90
    check-cast v3, Lscw;

    .line 91
    .line 92
    iget-object v4, v3, Lscw;->d:Lrdp;

    .line 93
    .line 94
    const-string v5, "__p13n_user_excluded"

    .line 95
    .line 96
    invoke-virtual {v4, v5}, Lrdp;->d(Ljava/lang/String;)Z

    .line 97
    .line 98
    .line 99
    move-result v4

    .line 100
    if-eqz v4, :cond_2

    .line 101
    .line 102
    iget-wide v3, v3, Lscw;->b:J

    .line 103
    .line 104
    goto :goto_2

    .line 105
    :cond_2
    sget-object v4, Lrys;->d:Lrys;

    .line 106
    .line 107
    new-instance v5, Lryl;

    .line 108
    .line 109
    const/4 v6, 0x0

    .line 110
    invoke-direct {v5, p0, v6}, Lryl;-><init>(Ljava/lang/Object;I)V

    .line 111
    .line 112
    .line 113
    invoke-static {v0, v3, v1, v4, v5}, Lryp;->e(Lscn;Lscw;Ljava/util/List;Lrys;Lryo;)V

    .line 114
    .line 115
    .line 116
    :goto_2
    goto :goto_1

    .line 117
    :cond_3
    invoke-interface {v1}, Ljava/util/List;->size()I

    .line 118
    .line 119
    .line 120
    move-result v0

    .line 121
    int-to-long v2, v0

    .line 122
    iget-object v0, p0, Lryn;->d:Lrym;

    .line 123
    .line 124
    iget-wide v4, v0, Lrym;->d:J

    .line 125
    .line 126
    cmp-long v2, v2, v4

    .line 127
    .line 128
    const/4 v3, 0x0

    .line 129
    if-ltz v2, :cond_4

    .line 130
    .line 131
    invoke-interface {v1}, Ljava/util/List;->isEmpty()Z

    .line 132
    .line 133
    .line 134
    move-result v2

    .line 135
    if-nez v2, :cond_4

    .line 136
    .line 137
    iget-object v0, v0, Lrym;->e:Lryt;

    .line 138
    .line 139
    invoke-static {v1, v0}, Lryp;->c(Ljava/util/List;Lryt;)V

    .line 140
    .line 141
    .line 142
    iget-object v0, p0, Lryn;->b:Ljava/lang/String;

    .line 143
    .line 144
    new-instance v2, Lryq;

    .line 145
    .line 146
    invoke-static {v1}, Lwyx;->n(Ljava/util/Collection;)Lwyx;

    .line 147
    .line 148
    .line 149
    move-result-object v1

    .line 150
    invoke-direct {v2, v0, v1}, Lryq;-><init>(Ljava/lang/String;Lwyx;)V

    .line 151
    .line 152
    .line 153
    iget-object v0, p0, Lryn;->c:Lscx;

    .line 154
    .line 155
    invoke-static {v0}, Lnia;->a(Ljava/lang/AutoCloseable;)V

    .line 156
    .line 157
    .line 158
    iput-object v3, p0, Lryn;->c:Lscx;

    .line 159
    .line 160
    move-object p0, v2

    .line 161
    goto :goto_3

    .line 162
    :cond_4
    iget-object v0, p0, Lryn;->b:Ljava/lang/String;

    .line 163
    .line 164
    invoke-interface {v1}, Ljava/util/List;->size()I

    .line 165
    .line 166
    .line 167
    iget-object v1, p0, Lryn;->c:Lscx;

    .line 168
    .line 169
    invoke-static {v1}, Lnia;->a(Ljava/lang/AutoCloseable;)V

    .line 170
    .line 171
    .line 172
    iput-object v3, p0, Lryn;->c:Lscx;

    .line 173
    .line 174
    new-instance p0, Lryq;

    .line 175
    .line 176
    sget-object v1, Lxed;->a:Lwyx;

    .line 177
    .line 178
    invoke-direct {p0, v0, v1}, Lryq;-><init>(Ljava/lang/String;Lwyx;)V

    .line 179
    .line 180
    .line 181
    :goto_3
    return-object p0
.end method

.method public final close()V
    .locals 1

    .line 1
    iget-object v0, p0, Lryn;->c:Lscx;

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    invoke-static {v0}, Lnia;->a(Ljava/lang/AutoCloseable;)V

    .line 6
    .line 7
    .line 8
    const/4 v0, 0x0

    .line 9
    iput-object v0, p0, Lryn;->c:Lscx;

    .line 10
    .line 11
    :cond_0
    return-void
.end method

.method public final hasNext()Z
    .locals 0

    .line 1
    iget-object p0, p0, Lryn;->c:Lscx;

    .line 2
    .line 3
    if-eqz p0, :cond_0

    .line 4
    .line 5
    invoke-interface {p0}, Lscx;->hasNext()Z

    .line 6
    .line 7
    .line 8
    move-result p0

    .line 9
    if-eqz p0, :cond_0

    .line 10
    .line 11
    const/4 p0, 0x1

    .line 12
    goto :goto_0

    .line 13
    :cond_0
    const/4 p0, 0x0

    .line 14
    :goto_0
    return p0
.end method

.method public final bridge synthetic next()Ljava/lang/Object;
    .locals 0

    .line 1
    invoke-virtual {p0}, Lryn;->a()Lryq;

    .line 2
    .line 3
    .line 4
    move-result-object p0

    .line 5
    return-object p0
.end method
