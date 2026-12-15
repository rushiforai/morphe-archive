.class public final Lrze;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lryg;


# static fields
.field private static final a:Lxhg;

.field private static final b:Lzln;


# instance fields
.field private final c:Lnch;

.field private final d:Lrzc;

.field private final e:Lsda;

.field private final f:Ljava/util/Queue;

.field private g:Lzlm;

.field private h:Lscx;

.field private final i:Lscn;

.field private j:I


# direct methods
.method static constructor <clinit>()V
    .locals 2

    .line 1
    const-string v0, "com/google/android/libraries/inputmethod/trainingcache/impls/nebulaematerializer/ConversationContextMaterializer"

    .line 2
    .line 3
    invoke-static {v0}, Lxhg;->i(Ljava/lang/String;)Lxhg;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    sput-object v0, Lrze;->a:Lxhg;

    .line 8
    .line 9
    sget-object v0, Lzln;->a:Lzln;

    .line 10
    .line 11
    sput-object v0, Lrze;->b:Lzln;

    .line 12
    .line 13
    iget-object v1, v0, Lzln;->b:Ljava/lang/String;

    .line 14
    .line 15
    iget-object v1, v0, Lzln;->c:Ljava/lang/String;

    .line 16
    .line 17
    iget-object v1, v0, Lzln;->d:Ljava/lang/String;

    .line 18
    .line 19
    iget-object v1, v0, Lzln;->e:Ljava/lang/String;

    .line 20
    .line 21
    iget-object v1, v0, Lzln;->f:Ljava/lang/String;

    .line 22
    .line 23
    iget-object v1, v0, Lzln;->g:Ljava/lang/String;

    .line 24
    .line 25
    iget-object v0, v0, Lzln;->h:Ljava/lang/String;

    .line 26
    .line 27
    return-void
.end method

.method public constructor <init>(Landroid/content/Context;Lscn;)V
    .locals 3

    .line 1
    invoke-static {p1}, Lncg;->a(Landroid/content/Context;)Lnch;

    .line 2
    .line 3
    .line 4
    move-result-object p1

    .line 5
    new-instance v0, Lrzi;

    .line 6
    .line 7
    const/4 v1, 0x1

    .line 8
    invoke-direct {v0, v1}, Lrzi;-><init>(I)V

    .line 9
    .line 10
    .line 11
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 12
    .line 13
    .line 14
    new-instance v2, Ljava/util/ArrayDeque;

    .line 15
    .line 16
    invoke-direct {v2}, Ljava/util/ArrayDeque;-><init>()V

    .line 17
    .line 18
    .line 19
    iput-object v2, p0, Lrze;->f:Ljava/util/Queue;

    .line 20
    .line 21
    const/4 v2, 0x0

    .line 22
    iput-object v2, p0, Lrze;->g:Lzlm;

    .line 23
    .line 24
    iput-object v2, p0, Lrze;->h:Lscx;

    .line 25
    .line 26
    iput v1, p0, Lrze;->j:I

    .line 27
    .line 28
    iput-object p2, p0, Lrze;->i:Lscn;

    .line 29
    .line 30
    iput-object p1, p0, Lrze;->c:Lnch;

    .line 31
    .line 32
    iput-object v0, p0, Lrze;->d:Lrzc;

    .line 33
    .line 34
    new-instance p1, Lsda;

    .line 35
    .line 36
    sget-object p2, Lnhz;->a:Lmph;

    .line 37
    .line 38
    invoke-direct {p1, p2}, Lscd;-><init>(Lmph;)V

    .line 39
    .line 40
    .line 41
    iput-object p1, p0, Lrze;->e:Lsda;

    .line 42
    .line 43
    return-void
.end method

.method static f(Lrzc;Lscn;JLzll;)Lrzd;
    .locals 11

    .line 1
    iget v3, p4, Lzll;->c:I

    .line 2
    .line 3
    iget v4, p4, Lzll;->e:I

    .line 4
    .line 5
    iget-object v0, p4, Lzll;->d:Laawq;

    .line 6
    .line 7
    if-nez v0, :cond_0

    .line 8
    .line 9
    sget-object v0, Laawq;->a:Laawq;

    .line 10
    .line 11
    :cond_0
    iget-wide v0, v0, Laawq;->b:J

    .line 12
    .line 13
    const-wide/16 v5, 0x0

    .line 14
    .line 15
    cmp-long v0, v0, v5

    .line 16
    .line 17
    const/4 v8, 0x0

    .line 18
    if-gtz v0, :cond_2

    .line 19
    .line 20
    iget-object v0, p4, Lzll;->d:Laawq;

    .line 21
    .line 22
    if-nez v0, :cond_1

    .line 23
    .line 24
    sget-object v0, Laawq;->a:Laawq;

    .line 25
    .line 26
    :cond_1
    iget v0, v0, Laawq;->c:I

    .line 27
    .line 28
    if-gtz v0, :cond_2

    .line 29
    .line 30
    move-object v0, v8

    .line 31
    goto :goto_0

    .line 32
    :cond_2
    iget-object v0, p4, Lzll;->d:Laawq;

    .line 33
    .line 34
    if-nez v0, :cond_3

    .line 35
    .line 36
    sget-object v0, Laawq;->a:Laawq;

    .line 37
    .line 38
    :cond_3
    invoke-static {v0}, Laatr;->h(Laawq;)Lj$/time/Duration;

    .line 39
    .line 40
    .line 41
    move-result-object v0

    .line 42
    :goto_0
    iget-object v1, p4, Lzll;->f:Laawq;

    .line 43
    .line 44
    if-nez v1, :cond_4

    .line 45
    .line 46
    sget-object v2, Laawq;->a:Laawq;

    .line 47
    .line 48
    goto :goto_1

    .line 49
    :cond_4
    move-object v2, v1

    .line 50
    :goto_1
    iget-wide v9, v2, Laawq;->b:J

    .line 51
    .line 52
    cmp-long v2, v9, v5

    .line 53
    .line 54
    if-gtz v2, :cond_6

    .line 55
    .line 56
    if-nez v1, :cond_5

    .line 57
    .line 58
    sget-object v2, Laawq;->a:Laawq;

    .line 59
    .line 60
    goto :goto_2

    .line 61
    :cond_5
    move-object v2, v1

    .line 62
    :goto_2
    iget v2, v2, Laawq;->c:I

    .line 63
    .line 64
    if-gtz v2, :cond_6

    .line 65
    .line 66
    move-object v6, v8

    .line 67
    goto :goto_3

    .line 68
    :cond_6
    if-nez v1, :cond_7

    .line 69
    .line 70
    sget-object v1, Laawq;->a:Laawq;

    .line 71
    .line 72
    :cond_7
    invoke-static {v1}, Laatr;->h(Laawq;)Lj$/time/Duration;

    .line 73
    .line 74
    .line 75
    move-result-object v1

    .line 76
    move-object v6, v1

    .line 77
    :goto_3
    iget-object v9, p4, Lzll;->g:Ljava/lang/String;

    .line 78
    .line 79
    iget-object p4, p4, Lzll;->h:Ljava/lang/String;

    .line 80
    .line 81
    move-object v5, v0

    .line 82
    new-instance v0, Lryj;

    .line 83
    .line 84
    sget-object v7, Lryt;->a:Lryt;

    .line 85
    .line 86
    move-wide v1, p2

    .line 87
    invoke-direct/range {v0 .. v7}, Lryj;-><init>(JIILj$/time/Duration;Lj$/time/Duration;Lryt;)V

    .line 88
    .line 89
    .line 90
    :try_start_0
    sget-object p2, Lsac;->k:Lsac;

    .line 91
    .line 92
    invoke-interface {p0, p2, p1, v0}, Lrzc;->a(Lrdg;Lscn;Lryj;)Lryu;

    .line 93
    .line 94
    .line 95
    move-result-object p0
    :try_end_0
    .catch Ljava/lang/RuntimeException; {:try_start_0 .. :try_end_0} :catch_0

    .line 96
    :try_start_1
    invoke-interface {p0}, Lryu;->hasNext()Z

    .line 97
    .line 98
    .line 99
    move-result p1

    .line 100
    if-eqz p1, :cond_b

    .line 101
    .line 102
    move-object p1, p0

    .line 103
    check-cast p1, Lryk;

    .line 104
    .line 105
    invoke-virtual {p1}, Lryk;->a()Lryq;

    .line 106
    .line 107
    .line 108
    move-result-object p1

    .line 109
    new-instance p2, Ljava/util/ArrayList;

    .line 110
    .line 111
    invoke-direct {p2}, Ljava/util/ArrayList;-><init>()V

    .line 112
    .line 113
    .line 114
    new-instance p3, Lwys;

    .line 115
    .line 116
    const/4 v0, 0x4

    .line 117
    invoke-direct {p3, v0}, Lwym;-><init>(I)V

    .line 118
    .line 119
    .line 120
    iget-object p1, p1, Lryq;->b:Lwyx;

    .line 121
    .line 122
    const/4 v0, 0x0

    .line 123
    invoke-virtual {p1, v0}, Lwyx;->E(I)Lxfp;

    .line 124
    .line 125
    .line 126
    move-result-object p1

    .line 127
    :goto_4
    invoke-interface {p1}, Ljava/util/Iterator;->hasNext()Z

    .line 128
    .line 129
    .line 130
    move-result v0

    .line 131
    if-eqz v0, :cond_a

    .line 132
    .line 133
    invoke-interface {p1}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 134
    .line 135
    .line 136
    move-result-object v0

    .line 137
    check-cast v0, Lryr;

    .line 138
    .line 139
    iget-object v3, v0, Lryr;->a:Ljava/lang/String;

    .line 140
    .line 141
    invoke-static {v3}, Lwcs;->bG(Ljava/lang/String;)Z

    .line 142
    .line 143
    .line 144
    move-result v4

    .line 145
    if-nez v4, :cond_9

    .line 146
    .line 147
    iget-object v0, v0, Lryr;->c:Lrys;

    .line 148
    .line 149
    sget-object v4, Lrys;->b:Lrys;

    .line 150
    .line 151
    if-ne v0, v4, :cond_8

    .line 152
    .line 153
    new-instance v0, Ljava/lang/StringBuilder;

    .line 154
    .line 155
    invoke-direct {v0}, Ljava/lang/StringBuilder;-><init>()V

    .line 156
    .line 157
    .line 158
    invoke-virtual {v0, v9}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 159
    .line 160
    .line 161
    invoke-virtual {v0, v3}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 162
    .line 163
    .line 164
    invoke-virtual {v0, p4}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 165
    .line 166
    .line 167
    invoke-virtual {v0}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 168
    .line 169
    .line 170
    move-result-object v0

    .line 171
    invoke-interface {p2, v0}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 172
    .line 173
    .line 174
    invoke-virtual {p3, v3}, Lwys;->h(Ljava/lang/Object;)V

    .line 175
    .line 176
    .line 177
    goto :goto_5

    .line 178
    :cond_8
    invoke-interface {p2, v3}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 179
    .line 180
    .line 181
    :cond_9
    :goto_5
    goto :goto_4

    .line 182
    :cond_a
    new-instance p1, Lrzd;

    .line 183
    .line 184
    invoke-static {p2}, La;->d(Ljava/lang/Iterable;)Ljava/lang/String;

    .line 185
    .line 186
    .line 187
    move-result-object p2

    .line 188
    invoke-virtual {p3}, Lwys;->g()Lwyx;

    .line 189
    .line 190
    .line 191
    move-result-object p3

    .line 192
    invoke-direct {p1, p2, p3}, Lrzd;-><init>(Ljava/lang/String;Lwyx;)V

    .line 193
    .line 194
    .line 195
    goto :goto_6

    .line 196
    :cond_b
    new-instance p1, Lrzd;

    .line 197
    .line 198
    const-string p2, ""

    .line 199
    .line 200
    sget-object p3, Lxed;->a:Lwyx;

    .line 201
    .line 202
    invoke-direct {p1, p2, p3}, Lrzd;-><init>(Ljava/lang/String;Lwyx;)V
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 203
    .line 204
    .line 205
    :goto_6
    :try_start_2
    invoke-interface {p0}, Lryu;->close()V
    :try_end_2
    .catch Ljava/lang/RuntimeException; {:try_start_2 .. :try_end_2} :catch_0

    .line 206
    .line 207
    .line 208
    move-object v8, p1

    .line 209
    goto :goto_8

    .line 210
    :catchall_0
    move-exception v0

    .line 211
    move-object p1, v0

    .line 212
    :try_start_3
    invoke-interface {p0}, Lryu;->close()V
    :try_end_3
    .catchall {:try_start_3 .. :try_end_3} :catchall_1

    .line 213
    .line 214
    .line 215
    goto :goto_7

    .line 216
    :catchall_1
    move-exception v0

    .line 217
    move-object p0, v0

    .line 218
    :try_start_4
    invoke-virtual {p1, p0}, Ljava/lang/Throwable;->addSuppressed(Ljava/lang/Throwable;)V

    .line 219
    .line 220
    .line 221
    :goto_7
    throw p1
    :try_end_4
    .catch Ljava/lang/RuntimeException; {:try_start_4 .. :try_end_4} :catch_0

    .line 222
    :catch_0
    move-exception v0

    .line 223
    move-object p0, v0

    .line 224
    sget-object p1, Lrze;->a:Lxhg;

    .line 225
    .line 226
    invoke-virtual {p1}, Lxgw;->d()Lxhu;

    .line 227
    .line 228
    .line 229
    move-result-object p1

    .line 230
    check-cast p1, Lxhd;

    .line 231
    .line 232
    invoke-interface {p1, p0}, Lxhd;->i(Ljava/lang/Throwable;)Lxhu;

    .line 233
    .line 234
    .line 235
    move-result-object p0

    .line 236
    check-cast p0, Lxhd;

    .line 237
    .line 238
    const/16 p1, 0x148

    .line 239
    .line 240
    const-string p2, "ConversationContextMaterializer.java"

    .line 241
    .line 242
    const-string p3, "com/google/android/libraries/inputmethod/trainingcache/impls/nebulaematerializer/ConversationContextMaterializer"

    .line 243
    .line 244
    const-string p4, "buildConversationContext"

    .line 245
    .line 246
    invoke-interface {p0, p3, p4, p1, p2}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 247
    .line 248
    .line 249
    move-result-object p0

    .line 250
    check-cast p0, Lxhd;

    .line 251
    .line 252
    const-string p1, "Failed to extract conversation context for session %d."

    .line 253
    .line 254
    invoke-interface {p0, p1, v1, v2}, Lxhd;->v(Ljava/lang/String;J)V

    .line 255
    .line 256
    .line 257
    :goto_8
    return-object v8
.end method


# virtual methods
.method public final a()Lwyx;
    .locals 26

    .line 1
    move-object/from16 v0, p0

    .line 2
    .line 3
    iget-object v1, v0, Lrze;->h:Lscx;

    .line 4
    .line 5
    iget-object v2, v0, Lrze;->g:Lzlm;

    .line 6
    .line 7
    if-eqz v1, :cond_11

    .line 8
    .line 9
    if-eqz v2, :cond_11

    .line 10
    .line 11
    new-instance v3, Ljava/util/ArrayList;

    .line 12
    .line 13
    const/16 v4, 0xa

    .line 14
    .line 15
    invoke-direct {v3, v4}, Ljava/util/ArrayList;-><init>(I)V

    .line 16
    .line 17
    .line 18
    :goto_0
    invoke-interface {v3}, Ljava/util/List;->size()I

    .line 19
    .line 20
    .line 21
    move-result v5

    .line 22
    if-ge v5, v4, :cond_0

    .line 23
    .line 24
    iget-object v5, v0, Lrze;->f:Ljava/util/Queue;

    .line 25
    .line 26
    invoke-interface {v5}, Ljava/util/Queue;->poll()Ljava/lang/Object;

    .line 27
    .line 28
    .line 29
    move-result-object v5

    .line 30
    check-cast v5, Lryf;

    .line 31
    .line 32
    if-nez v5, :cond_10

    .line 33
    .line 34
    :cond_0
    :goto_1
    invoke-interface {v1}, Lscx;->hasNext()Z

    .line 35
    .line 36
    .line 37
    move-result v5

    .line 38
    if-eqz v5, :cond_f

    .line 39
    .line 40
    invoke-interface {v3}, Ljava/util/List;->size()I

    .line 41
    .line 42
    .line 43
    move-result v5

    .line 44
    if-ge v5, v4, :cond_f

    .line 45
    .line 46
    invoke-interface {v1}, Lscx;->next()Ljava/lang/Object;

    .line 47
    .line 48
    .line 49
    move-result-object v5

    .line 50
    iget-object v6, v2, Lzlm;->d:Lzll;

    .line 51
    .line 52
    if-nez v6, :cond_1

    .line 53
    .line 54
    sget-object v6, Lzll;->a:Lzll;

    .line 55
    .line 56
    :cond_1
    iget-object v7, v0, Lrze;->d:Lrzc;

    .line 57
    .line 58
    iget-object v8, v0, Lrze;->i:Lscn;

    .line 59
    .line 60
    check-cast v5, Lscw;

    .line 61
    .line 62
    iget-wide v9, v5, Lscw;->b:J

    .line 63
    .line 64
    invoke-static {v7, v8, v9, v10, v6}, Lrze;->f(Lrzc;Lscn;JLzll;)Lrzd;

    .line 65
    .line 66
    .line 67
    move-result-object v7

    .line 68
    if-eqz v7, :cond_c

    .line 69
    .line 70
    iget-object v12, v7, Lrzd;->a:Ljava/lang/String;

    .line 71
    .line 72
    invoke-virtual {v12}, Ljava/lang/String;->isEmpty()Z

    .line 73
    .line 74
    .line 75
    move-result v13

    .line 76
    if-nez v13, :cond_c

    .line 77
    .line 78
    invoke-virtual {v5}, Lscw;->b()Laayi;

    .line 79
    .line 80
    .line 81
    move-result-object v13

    .line 82
    check-cast v13, Lzli;

    .line 83
    .line 84
    iget-object v13, v13, Lzli;->l:Ljava/lang/String;

    .line 85
    .line 86
    invoke-virtual {v5}, Lscw;->b()Laayi;

    .line 87
    .line 88
    .line 89
    move-result-object v14

    .line 90
    check-cast v14, Lzli;

    .line 91
    .line 92
    iget-object v14, v14, Lzli;->m:Ljava/lang/String;

    .line 93
    .line 94
    iget-object v15, v5, Lscw;->a:Lj$/time/Instant;

    .line 95
    .line 96
    move-object/from16 v16, v12

    .line 97
    .line 98
    invoke-virtual {v15}, Lj$/time/Instant;->toEpochMilli()J

    .line 99
    .line 100
    .line 101
    move-result-wide v11

    .line 102
    sget-object v17, Laeiu;->a:Laeiu;

    .line 103
    .line 104
    invoke-virtual/range {v17 .. v17}, Laaxe;->n()Laawz;

    .line 105
    .line 106
    .line 107
    move-result-object v4

    .line 108
    const/16 v17, 0x0

    .line 109
    .line 110
    sget-object v8, Lrze;->b:Lzln;

    .line 111
    .line 112
    move-object/from16 v18, v1

    .line 113
    .line 114
    iget-object v1, v8, Lzln;->b:Ljava/lang/String;

    .line 115
    .line 116
    sget-object v19, Laeir;->a:Laeir;

    .line 117
    .line 118
    move-object/from16 v20, v2

    .line 119
    .line 120
    invoke-virtual/range {v19 .. v19}, Laaxe;->n()Laawz;

    .line 121
    .line 122
    .line 123
    move-result-object v2

    .line 124
    sget-object v21, Laeio;->a:Laeio;

    .line 125
    .line 126
    move-object/from16 v22, v5

    .line 127
    .line 128
    invoke-virtual/range {v21 .. v21}, Laaxe;->n()Laawz;

    .line 129
    .line 130
    .line 131
    move-result-object v5

    .line 132
    move-object/from16 v23, v13

    .line 133
    .line 134
    invoke-static/range {v16 .. v16}, Laawg;->u(Ljava/lang/String;)Laawg;

    .line 135
    .line 136
    .line 137
    move-result-object v13

    .line 138
    invoke-virtual {v5, v13}, Laawz;->dd(Laawg;)V

    .line 139
    .line 140
    .line 141
    invoke-virtual {v2}, Laawz;->O()V

    .line 142
    .line 143
    .line 144
    iget-object v13, v2, Laawz;->b:Laaxe;

    .line 145
    .line 146
    check-cast v13, Laeir;

    .line 147
    .line 148
    invoke-virtual {v5}, Laawz;->J()Laaxe;

    .line 149
    .line 150
    .line 151
    move-result-object v5

    .line 152
    check-cast v5, Laeio;

    .line 153
    .line 154
    invoke-static {v5}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 155
    .line 156
    .line 157
    iput-object v5, v13, Laeir;->c:Ljava/lang/Object;

    .line 158
    .line 159
    const/4 v5, 0x1

    .line 160
    iput v5, v13, Laeir;->b:I

    .line 161
    .line 162
    invoke-virtual {v2}, Laawz;->J()Laaxe;

    .line 163
    .line 164
    .line 165
    move-result-object v2

    .line 166
    check-cast v2, Laeir;

    .line 167
    .line 168
    invoke-virtual {v4, v1, v2}, Laawz;->de(Ljava/lang/String;Laeir;)V

    .line 169
    .line 170
    .line 171
    iget-object v1, v8, Lzln;->c:Ljava/lang/String;

    .line 172
    .line 173
    invoke-virtual/range {v19 .. v19}, Laaxe;->n()Laawz;

    .line 174
    .line 175
    .line 176
    move-result-object v2

    .line 177
    invoke-virtual/range {v21 .. v21}, Laaxe;->n()Laawz;

    .line 178
    .line 179
    .line 180
    move-result-object v13

    .line 181
    invoke-static/range {v23 .. v23}, Laawg;->u(Ljava/lang/String;)Laawg;

    .line 182
    .line 183
    .line 184
    move-result-object v5

    .line 185
    invoke-virtual {v13, v5}, Laawz;->dd(Laawg;)V

    .line 186
    .line 187
    .line 188
    invoke-virtual {v2}, Laawz;->O()V

    .line 189
    .line 190
    .line 191
    iget-object v5, v2, Laawz;->b:Laaxe;

    .line 192
    .line 193
    check-cast v5, Laeir;

    .line 194
    .line 195
    invoke-virtual {v13}, Laawz;->J()Laaxe;

    .line 196
    .line 197
    .line 198
    move-result-object v13

    .line 199
    check-cast v13, Laeio;

    .line 200
    .line 201
    invoke-static {v13}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 202
    .line 203
    .line 204
    iput-object v13, v5, Laeir;->c:Ljava/lang/Object;

    .line 205
    .line 206
    const/4 v13, 0x1

    .line 207
    iput v13, v5, Laeir;->b:I

    .line 208
    .line 209
    invoke-virtual {v2}, Laawz;->J()Laaxe;

    .line 210
    .line 211
    .line 212
    move-result-object v2

    .line 213
    check-cast v2, Laeir;

    .line 214
    .line 215
    invoke-virtual {v4, v1, v2}, Laawz;->de(Ljava/lang/String;Laeir;)V

    .line 216
    .line 217
    .line 218
    iget-object v1, v8, Lzln;->d:Ljava/lang/String;

    .line 219
    .line 220
    invoke-virtual/range {v19 .. v19}, Laaxe;->n()Laawz;

    .line 221
    .line 222
    .line 223
    move-result-object v2

    .line 224
    sget-object v5, Laeiw;->a:Laeiw;

    .line 225
    .line 226
    invoke-virtual {v5}, Laaxe;->n()Laawz;

    .line 227
    .line 228
    .line 229
    move-result-object v13

    .line 230
    move-object/from16 v23, v5

    .line 231
    .line 232
    iget v5, v0, Lrze;->j:I

    .line 233
    .line 234
    move/from16 v24, v5

    .line 235
    .line 236
    add-int/lit8 v5, v24, -0x1

    .line 237
    .line 238
    if-eqz v24, :cond_b

    .line 239
    .line 240
    move-object/from16 v24, v6

    .line 241
    .line 242
    int-to-long v5, v5

    .line 243
    invoke-virtual {v13, v5, v6}, Laawz;->dh(J)V

    .line 244
    .line 245
    .line 246
    invoke-virtual {v2}, Laawz;->O()V

    .line 247
    .line 248
    .line 249
    iget-object v5, v2, Laawz;->b:Laaxe;

    .line 250
    .line 251
    check-cast v5, Laeir;

    .line 252
    .line 253
    invoke-virtual {v13}, Laawz;->J()Laaxe;

    .line 254
    .line 255
    .line 256
    move-result-object v6

    .line 257
    check-cast v6, Laeiw;

    .line 258
    .line 259
    invoke-static {v6}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 260
    .line 261
    .line 262
    iput-object v6, v5, Laeir;->c:Ljava/lang/Object;

    .line 263
    .line 264
    const/4 v6, 0x3

    .line 265
    iput v6, v5, Laeir;->b:I

    .line 266
    .line 267
    invoke-virtual {v2}, Laawz;->J()Laaxe;

    .line 268
    .line 269
    .line 270
    move-result-object v2

    .line 271
    check-cast v2, Laeir;

    .line 272
    .line 273
    invoke-virtual {v4, v1, v2}, Laawz;->de(Ljava/lang/String;Laeir;)V

    .line 274
    .line 275
    .line 276
    iget-object v1, v8, Lzln;->e:Ljava/lang/String;

    .line 277
    .line 278
    invoke-virtual/range {v19 .. v19}, Laaxe;->n()Laawz;

    .line 279
    .line 280
    .line 281
    move-result-object v2

    .line 282
    invoke-virtual/range {v21 .. v21}, Laaxe;->n()Laawz;

    .line 283
    .line 284
    .line 285
    move-result-object v5

    .line 286
    invoke-static {v14}, Laawg;->u(Ljava/lang/String;)Laawg;

    .line 287
    .line 288
    .line 289
    move-result-object v13

    .line 290
    invoke-virtual {v5, v13}, Laawz;->dd(Laawg;)V

    .line 291
    .line 292
    .line 293
    invoke-virtual {v2}, Laawz;->O()V

    .line 294
    .line 295
    .line 296
    iget-object v13, v2, Laawz;->b:Laaxe;

    .line 297
    .line 298
    check-cast v13, Laeir;

    .line 299
    .line 300
    invoke-virtual {v5}, Laawz;->J()Laaxe;

    .line 301
    .line 302
    .line 303
    move-result-object v5

    .line 304
    check-cast v5, Laeio;

    .line 305
    .line 306
    invoke-static {v5}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 307
    .line 308
    .line 309
    iput-object v5, v13, Laeir;->c:Ljava/lang/Object;

    .line 310
    .line 311
    const/4 v5, 0x1

    .line 312
    iput v5, v13, Laeir;->b:I

    .line 313
    .line 314
    invoke-virtual {v2}, Laawz;->J()Laaxe;

    .line 315
    .line 316
    .line 317
    move-result-object v2

    .line 318
    check-cast v2, Laeir;

    .line 319
    .line 320
    invoke-virtual {v4, v1, v2}, Laawz;->de(Ljava/lang/String;Laeir;)V

    .line 321
    .line 322
    .line 323
    iget-object v1, v8, Lzln;->f:Ljava/lang/String;

    .line 324
    .line 325
    invoke-virtual/range {v19 .. v19}, Laaxe;->n()Laawz;

    .line 326
    .line 327
    .line 328
    move-result-object v2

    .line 329
    invoke-virtual/range {v23 .. v23}, Laaxe;->n()Laawz;

    .line 330
    .line 331
    .line 332
    move-result-object v5

    .line 333
    invoke-virtual {v5, v11, v12}, Laawz;->dh(J)V

    .line 334
    .line 335
    .line 336
    invoke-virtual {v2}, Laawz;->O()V

    .line 337
    .line 338
    .line 339
    iget-object v11, v2, Laawz;->b:Laaxe;

    .line 340
    .line 341
    check-cast v11, Laeir;

    .line 342
    .line 343
    invoke-virtual {v5}, Laawz;->J()Laaxe;

    .line 344
    .line 345
    .line 346
    move-result-object v5

    .line 347
    check-cast v5, Laeiw;

    .line 348
    .line 349
    invoke-static {v5}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 350
    .line 351
    .line 352
    iput-object v5, v11, Laeir;->c:Ljava/lang/Object;

    .line 353
    .line 354
    iput v6, v11, Laeir;->b:I

    .line 355
    .line 356
    invoke-virtual {v2}, Laawz;->J()Laaxe;

    .line 357
    .line 358
    .line 359
    move-result-object v2

    .line 360
    check-cast v2, Laeir;

    .line 361
    .line 362
    invoke-virtual {v4, v1, v2}, Laawz;->de(Ljava/lang/String;Laeir;)V

    .line 363
    .line 364
    .line 365
    iget-object v1, v8, Lzln;->h:Ljava/lang/String;

    .line 366
    .line 367
    invoke-virtual/range {v19 .. v19}, Laaxe;->n()Laawz;

    .line 368
    .line 369
    .line 370
    move-result-object v2

    .line 371
    invoke-virtual/range {v23 .. v23}, Laaxe;->n()Laawz;

    .line 372
    .line 373
    .line 374
    move-result-object v5

    .line 375
    invoke-virtual {v5, v9, v10}, Laawz;->dh(J)V

    .line 376
    .line 377
    .line 378
    invoke-virtual {v2}, Laawz;->O()V

    .line 379
    .line 380
    .line 381
    iget-object v9, v2, Laawz;->b:Laaxe;

    .line 382
    .line 383
    check-cast v9, Laeir;

    .line 384
    .line 385
    invoke-virtual {v5}, Laawz;->J()Laaxe;

    .line 386
    .line 387
    .line 388
    move-result-object v5

    .line 389
    check-cast v5, Laeiw;

    .line 390
    .line 391
    invoke-static {v5}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 392
    .line 393
    .line 394
    iput-object v5, v9, Laeir;->c:Ljava/lang/Object;

    .line 395
    .line 396
    iput v6, v9, Laeir;->b:I

    .line 397
    .line 398
    invoke-virtual {v2}, Laawz;->J()Laaxe;

    .line 399
    .line 400
    .line 401
    move-result-object v2

    .line 402
    check-cast v2, Laeir;

    .line 403
    .line 404
    invoke-virtual {v4, v1, v2}, Laawz;->de(Ljava/lang/String;Laeir;)V

    .line 405
    .line 406
    .line 407
    invoke-virtual/range {v22 .. v22}, Lscw;->b()Laayi;

    .line 408
    .line 409
    .line 410
    move-result-object v1

    .line 411
    check-cast v1, Lzli;

    .line 412
    .line 413
    invoke-static {v15, v1}, Lsdb;->d(Lj$/time/Instant;Lzli;)Ljava/lang/String;

    .line 414
    .line 415
    .line 416
    move-result-object v1

    .line 417
    invoke-static {v4, v1}, Lsdb;->j(Laawz;Ljava/lang/String;)V

    .line 418
    .line 419
    .line 420
    move-object/from16 v6, v24

    .line 421
    .line 422
    iget-boolean v1, v6, Lzll;->i:Z

    .line 423
    .line 424
    if-nez v1, :cond_2

    .line 425
    .line 426
    sget-object v1, Laeip;->a:Laeip;

    .line 427
    .line 428
    invoke-virtual {v1}, Laaxe;->n()Laawz;

    .line 429
    .line 430
    .line 431
    move-result-object v1

    .line 432
    invoke-virtual {v1}, Laawz;->O()V

    .line 433
    .line 434
    .line 435
    iget-object v2, v1, Laawz;->b:Laaxe;

    .line 436
    .line 437
    check-cast v2, Laeip;

    .line 438
    .line 439
    invoke-virtual {v4}, Laawz;->J()Laaxe;

    .line 440
    .line 441
    .line 442
    move-result-object v4

    .line 443
    check-cast v4, Laeiu;

    .line 444
    .line 445
    invoke-static {v4}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 446
    .line 447
    .line 448
    iput-object v4, v2, Laeip;->c:Laeiu;

    .line 449
    .line 450
    iget v4, v2, Laeip;->b:I

    .line 451
    .line 452
    const/16 v16, 0x1

    .line 453
    .line 454
    or-int/lit8 v4, v4, 0x1

    .line 455
    .line 456
    iput v4, v2, Laeip;->b:I

    .line 457
    .line 458
    invoke-virtual {v1}, Laawz;->J()Laaxe;

    .line 459
    .line 460
    .line 461
    move-result-object v1

    .line 462
    check-cast v1, Laeip;

    .line 463
    .line 464
    invoke-static {v1}, Lwyx;->q(Ljava/lang/Object;)Lwyx;

    .line 465
    .line 466
    .line 467
    move-result-object v1

    .line 468
    goto/16 :goto_8

    .line 469
    .line 470
    :cond_2
    new-instance v1, Ljava/util/LinkedHashSet;

    .line 471
    .line 472
    invoke-direct {v1}, Ljava/util/LinkedHashSet;-><init>()V

    .line 473
    .line 474
    .line 475
    iget-object v2, v7, Lrzd;->b:Lwyx;

    .line 476
    .line 477
    const/4 v5, 0x0

    .line 478
    :goto_2
    move-object v6, v2

    .line 479
    check-cast v6, Lxed;

    .line 480
    .line 481
    iget v6, v6, Lxed;->d:I

    .line 482
    .line 483
    if-ge v5, v6, :cond_8

    .line 484
    .line 485
    invoke-interface {v2, v5}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 486
    .line 487
    .line 488
    move-result-object v6

    .line 489
    check-cast v6, Ljava/lang/String;

    .line 490
    .line 491
    invoke-static {v6}, Lwcs;->bG(Ljava/lang/String;)Z

    .line 492
    .line 493
    .line 494
    move-result v7

    .line 495
    if-eqz v7, :cond_3

    .line 496
    .line 497
    sget-object v6, Lxed;->a:Lwyx;

    .line 498
    .line 499
    goto :goto_6

    .line 500
    :cond_3
    new-instance v7, Ljava/util/LinkedHashSet;

    .line 501
    .line 502
    invoke-direct {v7}, Ljava/util/LinkedHashSet;-><init>()V

    .line 503
    .line 504
    .line 505
    invoke-static {}, La$$ExternalSyntheticApiModelOutline1;->m()Landroid/icu/text/BreakIterator;

    .line 506
    .line 507
    .line 508
    move-result-object v9

    .line 509
    invoke-static {v9, v6}, La$$ExternalSyntheticApiModelOutline1;->m(Landroid/icu/text/BreakIterator;Ljava/lang/String;)V

    .line 510
    .line 511
    .line 512
    invoke-static {v9}, La$$ExternalSyntheticApiModelOutline1;->m$3(Landroid/icu/text/BreakIterator;)I

    .line 513
    .line 514
    .line 515
    move-result v10

    .line 516
    invoke-static {v9}, La$$ExternalSyntheticApiModelOutline1;->m$2(Landroid/icu/text/BreakIterator;)I

    .line 517
    .line 518
    .line 519
    move-result v11

    .line 520
    move/from16 v25, v11

    .line 521
    .line 522
    move v11, v10

    .line 523
    move/from16 v10, v25

    .line 524
    .line 525
    :goto_3
    const/4 v12, -0x1

    .line 526
    if-eq v10, v12, :cond_7

    .line 527
    .line 528
    invoke-virtual {v6, v11, v10}, Ljava/lang/String;->substring(II)Ljava/lang/String;

    .line 529
    .line 530
    .line 531
    move-result-object v11

    .line 532
    invoke-virtual {v11}, Ljava/lang/String;->isEmpty()Z

    .line 533
    .line 534
    .line 535
    move-result v12

    .line 536
    if-nez v12, :cond_6

    .line 537
    .line 538
    const/16 v12, 0x20e3

    .line 539
    .line 540
    invoke-virtual {v11, v12}, Ljava/lang/String;->indexOf(I)I

    .line 541
    .line 542
    .line 543
    move-result v12

    .line 544
    if-gez v12, :cond_4

    .line 545
    .line 546
    const/4 v12, 0x0

    .line 547
    :goto_4
    invoke-virtual {v11}, Ljava/lang/String;->length()I

    .line 548
    .line 549
    .line 550
    move-result v13

    .line 551
    if-ge v12, v13, :cond_6

    .line 552
    .line 553
    invoke-virtual {v11, v12}, Ljava/lang/String;->codePointAt(I)I

    .line 554
    .line 555
    .line 556
    move-result v13

    .line 557
    const/16 v14, 0x7f

    .line 558
    .line 559
    if-le v13, v14, :cond_5

    .line 560
    .line 561
    const/16 v14, 0x39

    .line 562
    .line 563
    invoke-static {v13, v14}, La$$ExternalSyntheticApiModelOutline1;->m(II)Z

    .line 564
    .line 565
    .line 566
    move-result v14

    .line 567
    if-eqz v14, :cond_5

    .line 568
    .line 569
    :cond_4
    invoke-interface {v7, v11}, Ljava/util/Set;->add(Ljava/lang/Object;)Z

    .line 570
    .line 571
    .line 572
    goto :goto_5

    .line 573
    :cond_5
    invoke-static {v13}, Ljava/lang/Character;->charCount(I)I

    .line 574
    .line 575
    .line 576
    move-result v13

    .line 577
    add-int/2addr v12, v13

    .line 578
    goto :goto_4

    .line 579
    :cond_6
    :goto_5
    invoke-static {v9}, La$$ExternalSyntheticApiModelOutline1;->m$2(Landroid/icu/text/BreakIterator;)I

    .line 580
    .line 581
    .line 582
    move-result v11

    .line 583
    move/from16 v25, v11

    .line 584
    .line 585
    move v11, v10

    .line 586
    move/from16 v10, v25

    .line 587
    .line 588
    goto :goto_3

    .line 589
    :cond_7
    invoke-static {v7}, Lwyx;->n(Ljava/util/Collection;)Lwyx;

    .line 590
    .line 591
    .line 592
    move-result-object v6

    .line 593
    :goto_6
    invoke-interface {v1, v6}, Ljava/util/Set;->addAll(Ljava/util/Collection;)Z

    .line 594
    .line 595
    .line 596
    add-int/lit8 v5, v5, 0x1

    .line 597
    .line 598
    goto :goto_2

    .line 599
    :cond_8
    invoke-interface {v1}, Ljava/util/Set;->isEmpty()Z

    .line 600
    .line 601
    .line 602
    move-result v2

    .line 603
    if-eqz v2, :cond_9

    .line 604
    .line 605
    sget-object v1, Lxed;->a:Lwyx;

    .line 606
    .line 607
    goto/16 :goto_8

    .line 608
    .line 609
    :cond_9
    new-instance v2, Ljava/util/ArrayList;

    .line 610
    .line 611
    invoke-interface {v1}, Ljava/util/Set;->size()I

    .line 612
    .line 613
    .line 614
    move-result v5

    .line 615
    invoke-direct {v2, v5}, Ljava/util/ArrayList;-><init>(I)V

    .line 616
    .line 617
    .line 618
    invoke-interface {v1}, Ljava/util/Set;->iterator()Ljava/util/Iterator;

    .line 619
    .line 620
    .line 621
    move-result-object v1

    .line 622
    :goto_7
    invoke-interface {v1}, Ljava/util/Iterator;->hasNext()Z

    .line 623
    .line 624
    .line 625
    move-result v5

    .line 626
    if-eqz v5, :cond_a

    .line 627
    .line 628
    invoke-interface {v1}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 629
    .line 630
    .line 631
    move-result-object v5

    .line 632
    check-cast v5, Ljava/lang/String;

    .line 633
    .line 634
    invoke-virtual {v4}, Laawz;->J()Laaxe;

    .line 635
    .line 636
    .line 637
    move-result-object v6

    .line 638
    check-cast v6, Laeiu;

    .line 639
    .line 640
    invoke-virtual {v6}, Laaxe;->q()Laawz;

    .line 641
    .line 642
    .line 643
    move-result-object v6

    .line 644
    iget-object v7, v8, Lzln;->g:Ljava/lang/String;

    .line 645
    .line 646
    invoke-virtual/range {v19 .. v19}, Laaxe;->n()Laawz;

    .line 647
    .line 648
    .line 649
    move-result-object v9

    .line 650
    invoke-virtual/range {v21 .. v21}, Laaxe;->n()Laawz;

    .line 651
    .line 652
    .line 653
    move-result-object v10

    .line 654
    invoke-static {v5}, Laawg;->u(Ljava/lang/String;)Laawg;

    .line 655
    .line 656
    .line 657
    move-result-object v5

    .line 658
    invoke-virtual {v10, v5}, Laawz;->dd(Laawg;)V

    .line 659
    .line 660
    .line 661
    invoke-virtual {v9}, Laawz;->O()V

    .line 662
    .line 663
    .line 664
    iget-object v5, v9, Laawz;->b:Laaxe;

    .line 665
    .line 666
    check-cast v5, Laeir;

    .line 667
    .line 668
    invoke-virtual {v10}, Laawz;->J()Laaxe;

    .line 669
    .line 670
    .line 671
    move-result-object v10

    .line 672
    check-cast v10, Laeio;

    .line 673
    .line 674
    invoke-static {v10}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 675
    .line 676
    .line 677
    iput-object v10, v5, Laeir;->c:Ljava/lang/Object;

    .line 678
    .line 679
    const/4 v13, 0x1

    .line 680
    iput v13, v5, Laeir;->b:I

    .line 681
    .line 682
    invoke-virtual {v9}, Laawz;->J()Laaxe;

    .line 683
    .line 684
    .line 685
    move-result-object v5

    .line 686
    check-cast v5, Laeir;

    .line 687
    .line 688
    invoke-virtual {v6, v7, v5}, Laawz;->de(Ljava/lang/String;Laeir;)V

    .line 689
    .line 690
    .line 691
    sget-object v5, Laeip;->a:Laeip;

    .line 692
    .line 693
    invoke-virtual {v5}, Laaxe;->n()Laawz;

    .line 694
    .line 695
    .line 696
    move-result-object v5

    .line 697
    invoke-virtual {v5}, Laawz;->O()V

    .line 698
    .line 699
    .line 700
    iget-object v7, v5, Laawz;->b:Laaxe;

    .line 701
    .line 702
    check-cast v7, Laeip;

    .line 703
    .line 704
    invoke-virtual {v6}, Laawz;->J()Laaxe;

    .line 705
    .line 706
    .line 707
    move-result-object v6

    .line 708
    check-cast v6, Laeiu;

    .line 709
    .line 710
    invoke-static {v6}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 711
    .line 712
    .line 713
    iput-object v6, v7, Laeip;->c:Laeiu;

    .line 714
    .line 715
    iget v6, v7, Laeip;->b:I

    .line 716
    .line 717
    const/16 v16, 0x1

    .line 718
    .line 719
    or-int/lit8 v6, v6, 0x1

    .line 720
    .line 721
    iput v6, v7, Laeip;->b:I

    .line 722
    .line 723
    invoke-virtual {v5}, Laawz;->J()Laaxe;

    .line 724
    .line 725
    .line 726
    move-result-object v5

    .line 727
    check-cast v5, Laeip;

    .line 728
    .line 729
    invoke-interface {v2, v5}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 730
    .line 731
    .line 732
    goto :goto_7

    .line 733
    :cond_a
    invoke-static {v2}, Lwyx;->n(Ljava/util/Collection;)Lwyx;

    .line 734
    .line 735
    .line 736
    move-result-object v1

    .line 737
    goto :goto_8

    .line 738
    :cond_b
    throw v17

    .line 739
    :cond_c
    move-object/from16 v18, v1

    .line 740
    .line 741
    move-object/from16 v20, v2

    .line 742
    .line 743
    const/16 v17, 0x0

    .line 744
    .line 745
    sget-object v1, Lxed;->a:Lwyx;

    .line 746
    .line 747
    :goto_8
    invoke-interface {v1}, Ljava/util/List;->size()I

    .line 748
    .line 749
    .line 750
    move-result v2

    .line 751
    const/4 v11, 0x0

    .line 752
    :goto_9
    if-ge v11, v2, :cond_e

    .line 753
    .line 754
    invoke-interface {v1, v11}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 755
    .line 756
    .line 757
    move-result-object v4

    .line 758
    check-cast v4, Laeip;

    .line 759
    .line 760
    new-instance v5, Lryf;

    .line 761
    .line 762
    invoke-virtual {v4}, Laavp;->j()[B

    .line 763
    .line 764
    .line 765
    move-result-object v4

    .line 766
    move-object/from16 v6, v17

    .line 767
    .line 768
    invoke-direct {v5, v6, v4}, Lryf;-><init>([B[B)V

    .line 769
    .line 770
    .line 771
    invoke-interface {v3}, Ljava/util/List;->size()I

    .line 772
    .line 773
    .line 774
    move-result v4

    .line 775
    const/16 v7, 0xa

    .line 776
    .line 777
    if-ge v4, v7, :cond_d

    .line 778
    .line 779
    invoke-interface {v3, v5}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 780
    .line 781
    .line 782
    goto :goto_a

    .line 783
    :cond_d
    iget-object v4, v0, Lrze;->f:Ljava/util/Queue;

    .line 784
    .line 785
    invoke-interface {v4, v5}, Ljava/util/Queue;->add(Ljava/lang/Object;)Z

    .line 786
    .line 787
    .line 788
    :goto_a
    add-int/lit8 v11, v11, 0x1

    .line 789
    .line 790
    move-object/from16 v17, v6

    .line 791
    .line 792
    goto :goto_9

    .line 793
    :cond_e
    move-object/from16 v1, v18

    .line 794
    .line 795
    move-object/from16 v2, v20

    .line 796
    .line 797
    const/16 v4, 0xa

    .line 798
    .line 799
    goto/16 :goto_1

    .line 800
    .line 801
    :cond_f
    invoke-static {v3}, Lwyx;->n(Ljava/util/Collection;)Lwyx;

    .line 802
    .line 803
    .line 804
    move-result-object v0

    .line 805
    goto :goto_b

    .line 806
    :cond_10
    invoke-interface {v3, v5}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 807
    .line 808
    .line 809
    goto/16 :goto_0

    .line 810
    .line 811
    :cond_11
    sget-object v0, Lxed;->a:Lwyx;

    .line 812
    .line 813
    :goto_b
    return-object v0
.end method

.method public final b(I)V
    .locals 0

    .line 1
    return-void
.end method

.method public final c(Ljava/lang/String;[B[B)V
    .locals 7

    .line 1
    const-string v5, "ConversationContextMaterializer.java"

    .line 2
    .line 3
    const-string p3, "com/google/android/libraries/inputmethod/trainingcache/impls/nebulaematerializer/ConversationContextMaterializer"

    .line 4
    .line 5
    if-eqz p2, :cond_3

    .line 6
    .line 7
    array-length v0, p2

    .line 8
    if-eqz v0, :cond_3

    .line 9
    .line 10
    :try_start_0
    invoke-static {}, Laawt;->a()Laawt;

    .line 11
    .line 12
    .line 13
    move-result-object v0

    .line 14
    sget-object v1, Laavs;->a:Laavs;

    .line 15
    .line 16
    invoke-static {v1, p2, v0}, Laaxe;->x(Laaxe;[BLaawt;)Laaxe;

    .line 17
    .line 18
    .line 19
    move-result-object v0

    .line 20
    check-cast v0, Laavs;

    .line 21
    .line 22
    iget-object v1, v0, Laavs;->b:Ljava/lang/String;

    .line 23
    .line 24
    const-string v2, "type.googleapis.com"

    .line 25
    .line 26
    invoke-virtual {v1, v2}, Ljava/lang/String;->startsWith(Ljava/lang/String;)Z

    .line 27
    .line 28
    .line 29
    move-result v1

    .line 30
    if-nez v1, :cond_0

    .line 31
    .line 32
    iget-object v1, v0, Laavs;->b:Ljava/lang/String;

    .line 33
    .line 34
    const-string v2, "ConversationContextCriteria"

    .line 35
    .line 36
    invoke-virtual {v1, v2}, Ljava/lang/String;->contains(Ljava/lang/CharSequence;)Z

    .line 37
    .line 38
    .line 39
    move-result v1
    :try_end_0
    .catch Laaya; {:try_start_0 .. :try_end_0} :catch_1

    .line 40
    if-eqz v1, :cond_1

    .line 41
    .line 42
    :cond_0
    :try_start_1
    iget-object v0, v0, Laavs;->c:Laawg;

    .line 43
    .line 44
    invoke-static {}, Laawt;->a()Laawt;

    .line 45
    .line 46
    .line 47
    move-result-object v1

    .line 48
    sget-object v2, Lzlm;->a:Lzlm;

    .line 49
    .line 50
    sget-object v2, Lzlm;->a:Lzlm;

    .line 51
    .line 52
    invoke-static {v2, v0, v1}, Laaxe;->v(Laaxe;Laawg;Laawt;)Laaxe;

    .line 53
    .line 54
    .line 55
    move-result-object v0

    .line 56
    check-cast v0, Lzlm;
    :try_end_1
    .catch Laaya; {:try_start_1 .. :try_end_1} :catch_0

    .line 57
    .line 58
    goto/16 :goto_0

    .line 59
    .line 60
    :catch_0
    move-exception v0

    .line 61
    :try_start_2
    sget-object v1, Lrze;->a:Lxhg;

    .line 62
    .line 63
    invoke-virtual {v1}, Lxgw;->d()Lxhu;

    .line 64
    .line 65
    .line 66
    move-result-object v1

    .line 67
    check-cast v1, Lxhd;

    .line 68
    .line 69
    invoke-interface {v1, v0}, Lxhd;->i(Ljava/lang/Throwable;)Lxhu;

    .line 70
    .line 71
    .line 72
    move-result-object v0

    .line 73
    check-cast v0, Lxhd;

    .line 74
    .line 75
    const-string v1, "parseCriteria"

    .line 76
    .line 77
    const/16 v2, 0x183

    .line 78
    .line 79
    invoke-interface {v0, p3, v1, v2, v5}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 80
    .line 81
    .line 82
    move-result-object v0

    .line 83
    check-cast v0, Lxhd;

    .line 84
    .line 85
    const-string v1, "[ConversationContextMaterializer] Failed to parse ConversationContextCriteria from Any value."

    .line 86
    .line 87
    invoke-interface {v0, v1}, Lxhd;->t(Ljava/lang/String;)V

    .line 88
    .line 89
    .line 90
    sget-object v0, Lzlm;->a:Lzlm;
    :try_end_2
    .catch Laaya; {:try_start_2 .. :try_end_2} :catch_1

    .line 91
    .line 92
    goto/16 :goto_0

    .line 93
    .line 94
    :catch_1
    move-exception v0

    .line 95
    move-object v6, v0

    .line 96
    sget-object v0, Lrze;->a:Lxhg;

    .line 97
    .line 98
    invoke-virtual {v0}, Lxgw;->d()Lxhu;

    .line 99
    .line 100
    .line 101
    move-result-object v0

    .line 102
    const-string v3, "parseCriteria"

    .line 103
    .line 104
    const/16 v4, 0x18a

    .line 105
    .line 106
    const-string v1, "[ConversationContextMaterializer] Failed to parse criteria as Any proto."

    .line 107
    .line 108
    const-string v2, "com/google/android/libraries/inputmethod/trainingcache/impls/nebulaematerializer/ConversationContextMaterializer"

    .line 109
    .line 110
    invoke-static/range {v0 .. v6}, La;->cs(Lxhu;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;CLjava/lang/String;Ljava/lang/Throwable;)V

    .line 111
    .line 112
    .line 113
    :cond_1
    :try_start_3
    invoke-static {}, Laawt;->a()Laawt;

    .line 114
    .line 115
    .line 116
    move-result-object v0

    .line 117
    sget-object v1, Lzlm;->a:Lzlm;

    .line 118
    .line 119
    invoke-static {v1, p2, v0}, Laaxe;->x(Laaxe;[BLaawt;)Laaxe;

    .line 120
    .line 121
    .line 122
    move-result-object v0

    .line 123
    check-cast v0, Lzlm;
    :try_end_3
    .catch Laaya; {:try_start_3 .. :try_end_3} :catch_2

    .line 124
    .line 125
    goto :goto_0

    .line 126
    :catch_2
    move-exception v0

    .line 127
    move-object v6, v0

    .line 128
    sget-object v0, Lrze;->a:Lxhg;

    .line 129
    .line 130
    invoke-virtual {v0}, Lxgw;->d()Lxhu;

    .line 131
    .line 132
    .line 133
    move-result-object v0

    .line 134
    const-string v3, "parseCriteria"

    .line 135
    .line 136
    const/16 v4, 0x192

    .line 137
    .line 138
    const-string v1, "[ConversationContextMaterializer] Failed to parse criteria directly as ConversationContextCriteria."

    .line 139
    .line 140
    const-string v2, "com/google/android/libraries/inputmethod/trainingcache/impls/nebulaematerializer/ConversationContextMaterializer"

    .line 141
    .line 142
    invoke-static/range {v0 .. v6}, La;->cs(Lxhu;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;CLjava/lang/String;Ljava/lang/Throwable;)V

    .line 143
    .line 144
    .line 145
    :try_start_4
    invoke-static {}, Laawt;->a()Laawt;

    .line 146
    .line 147
    .line 148
    move-result-object v0

    .line 149
    sget-object v1, Laavs;->a:Laavs;

    .line 150
    .line 151
    invoke-static {v1, p2, v0}, Laaxe;->x(Laaxe;[BLaawt;)Laaxe;

    .line 152
    .line 153
    .line 154
    move-result-object p2

    .line 155
    check-cast p2, Laavs;

    .line 156
    .line 157
    iget-object v0, p2, Laavs;->c:Laawg;

    .line 158
    .line 159
    invoke-virtual {v0}, Laawg;->y()Z

    .line 160
    .line 161
    .line 162
    move-result v0

    .line 163
    if-nez v0, :cond_2

    .line 164
    .line 165
    iget-object p2, p2, Laavs;->c:Laawg;

    .line 166
    .line 167
    invoke-static {}, Laawt;->a()Laawt;

    .line 168
    .line 169
    .line 170
    move-result-object v0

    .line 171
    sget-object v1, Lzlm;->a:Lzlm;

    .line 172
    .line 173
    invoke-static {v1, p2, v0}, Laaxe;->v(Laaxe;Laawg;Laawt;)Laaxe;

    .line 174
    .line 175
    .line 176
    move-result-object p2

    .line 177
    move-object v0, p2

    .line 178
    check-cast v0, Lzlm;
    :try_end_4
    .catch Laaya; {:try_start_4 .. :try_end_4} :catch_3

    .line 179
    .line 180
    goto :goto_0

    .line 181
    :catch_3
    move-exception v0

    .line 182
    move-object p2, v0

    .line 183
    move-object v6, p2

    .line 184
    sget-object p2, Lrze;->a:Lxhg;

    .line 185
    .line 186
    invoke-virtual {p2}, Lxgw;->d()Lxhu;

    .line 187
    .line 188
    .line 189
    move-result-object v0

    .line 190
    const-string v3, "parseCriteria"

    .line 191
    .line 192
    const/16 v4, 0x19e

    .line 193
    .line 194
    const-string v1, "[ConversationContextMaterializer] Failed to parse criteria as untyped Any."

    .line 195
    .line 196
    const-string v2, "com/google/android/libraries/inputmethod/trainingcache/impls/nebulaematerializer/ConversationContextMaterializer"

    .line 197
    .line 198
    invoke-static/range {v0 .. v6}, La;->cs(Lxhu;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;CLjava/lang/String;Ljava/lang/Throwable;)V

    .line 199
    .line 200
    .line 201
    :cond_2
    sget-object v0, Lzlm;->a:Lzlm;

    .line 202
    .line 203
    goto :goto_0

    .line 204
    :cond_3
    sget-object v0, Lzlm;->a:Lzlm;

    .line 205
    .line 206
    :goto_0
    iput-object v0, p0, Lrze;->g:Lzlm;

    .line 207
    .line 208
    iget-object p2, p0, Lrze;->f:Ljava/util/Queue;

    .line 209
    .line 210
    invoke-interface {p2}, Ljava/util/Queue;->clear()V

    .line 211
    .line 212
    .line 213
    iget-object p2, p0, Lrze;->c:Lnch;

    .line 214
    .line 215
    invoke-interface {p2}, Lnch;->b()Lnci;

    .line 216
    .line 217
    .line 218
    move-result-object p2

    .line 219
    const/4 v0, 0x1

    .line 220
    if-eqz p2, :cond_4

    .line 221
    .line 222
    iget p2, p2, Lnci;->b:I

    .line 223
    .line 224
    goto :goto_1

    .line 225
    :cond_4
    move p2, v0

    .line 226
    :goto_1
    iput p2, p0, Lrze;->j:I

    .line 227
    .line 228
    iget-object p2, p0, Lrze;->g:Lzlm;

    .line 229
    .line 230
    if-eqz p2, :cond_6

    .line 231
    .line 232
    iget v1, p2, Lzlm;->b:I

    .line 233
    .line 234
    and-int/2addr v1, v0

    .line 235
    if-eqz v1, :cond_6

    .line 236
    .line 237
    iget-object v0, p0, Lrze;->i:Lscn;

    .line 238
    .line 239
    sget-object v1, Lsac;->k:Lsac;

    .line 240
    .line 241
    iget-object p2, p2, Lzlm;->c:Lznh;

    .line 242
    .line 243
    if-nez p2, :cond_5

    .line 244
    .line 245
    sget-object p2, Lznh;->a:Lznh;

    .line 246
    .line 247
    :cond_5
    iget-object v2, p0, Lrze;->e:Lsda;

    .line 248
    .line 249
    invoke-virtual {v0, v1, p2, v2}, Lscn;->n(Lrdg;Laayi;Lscd;)Lscx;

    .line 250
    .line 251
    .line 252
    move-result-object p2

    .line 253
    iput-object p2, p0, Lrze;->h:Lscx;

    .line 254
    .line 255
    goto :goto_2

    .line 256
    :cond_6
    iget-object p2, p0, Lrze;->i:Lscn;

    .line 257
    .line 258
    sget-object v0, Lsac;->k:Lsac;

    .line 259
    .line 260
    invoke-virtual {p2, v0}, Lscn;->a(Lrdg;)Lscx;

    .line 261
    .line 262
    .line 263
    move-result-object p2

    .line 264
    iput-object p2, p0, Lrze;->h:Lscx;

    .line 265
    .line 266
    :goto_2
    sget-object p0, Lrze;->a:Lxhg;

    .line 267
    .line 268
    invoke-virtual {p0}, Lxgw;->b()Lxhu;

    .line 269
    .line 270
    .line 271
    move-result-object p0

    .line 272
    check-cast p0, Lxhd;

    .line 273
    .line 274
    const/16 p2, 0x85

    .line 275
    .line 276
    const-string v0, "ConversationContextMaterializer.java"

    .line 277
    .line 278
    const-string v1, "start"

    .line 279
    .line 280
    invoke-interface {p0, p3, v1, p2, v0}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 281
    .line 282
    .line 283
    move-result-object p0

    .line 284
    check-cast p0, Lxhd;

    .line 285
    .line 286
    const-string p2, "[ConversationContextMaterializer] Started for collection: %s"

    .line 287
    .line 288
    invoke-interface {p0, p2, p1}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 289
    .line 290
    .line 291
    return-void
.end method

.method public final close()V
    .locals 1

    .line 1
    iget-object v0, p0, Lrze;->h:Lscx;

    .line 2
    .line 3
    invoke-static {v0}, Lnia;->a(Ljava/lang/AutoCloseable;)V

    .line 4
    .line 5
    .line 6
    const/4 v0, 0x0

    .line 7
    iput-object v0, p0, Lrze;->h:Lscx;

    .line 8
    .line 9
    iget-object p0, p0, Lrze;->f:Ljava/util/Queue;

    .line 10
    .line 11
    invoke-interface {p0}, Ljava/util/Queue;->clear()V

    .line 12
    .line 13
    .line 14
    return-void
.end method

.method public final d()Z
    .locals 0

    .line 1
    const/4 p0, 0x1

    .line 2
    return p0
.end method

.method public final synthetic e(Ljava/lang/String;[B[BLsbo;)V
    .locals 0

    .line 1
    invoke-interface {p0, p1, p2, p3}, Lryg;->c(Ljava/lang/String;[B[B)V

    .line 2
    .line 3
    .line 4
    return-void
.end method
