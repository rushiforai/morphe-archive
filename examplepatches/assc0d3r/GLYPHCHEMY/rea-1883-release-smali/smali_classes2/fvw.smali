.class public final Lfvw;
.super Ljava/lang/Object;
.source "PG"


# static fields
.field public static final a:Lj$/time/Duration;

.field public static final b:Laday;

.field public static final f:Lfhf;


# instance fields
.field public final c:Ladci;

.field public final d:Lmph;

.field public final e:Lacxh;

.field private final g:Lnyp;

.field private final h:Lacxh;

.field private final i:Lzzx;


# direct methods
.method static constructor <clinit>()V
    .locals 2

    .line 1
    new-instance v0, Lfhf;

    .line 2
    .line 3
    invoke-direct {v0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    sput-object v0, Lfvw;->f:Lfhf;

    .line 7
    .line 8
    const-wide/16 v0, 0x1

    .line 9
    .line 10
    invoke-static {v0, v1}, Lj$/time/Duration;->ofMinutes(J)Lj$/time/Duration;

    .line 11
    .line 12
    .line 13
    move-result-object v0

    .line 14
    const-string v1, "ofMinutes(...)"

    .line 15
    .line 16
    invoke-static {v0, v1}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 17
    .line 18
    .line 19
    sput-object v0, Lfvw;->a:Lj$/time/Duration;

    .line 20
    .line 21
    new-instance v0, Laday;

    .line 22
    .line 23
    const-string v1, "\\s+"

    .line 24
    .line 25
    invoke-direct {v0, v1}, Laday;-><init>(Ljava/lang/String;)V

    .line 26
    .line 27
    .line 28
    sput-object v0, Lfvw;->b:Laday;

    .line 29
    .line 30
    return-void
.end method

.method public constructor <init>(Lnyp;Landroid/util/LruCache;Ladci;Lzzx;Lmph;Lacxh;)V
    .locals 4

    .line 1
    const-string v0, "itemCreator"

    .line 2
    .line 3
    invoke-static {p4, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    const-string v1, "clock"

    .line 7
    .line 8
    invoke-static {p5, v1}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 9
    .line 10
    .line 11
    new-instance v2, Ldlu;

    .line 12
    .line 13
    const/16 v3, 0x8

    .line 14
    .line 15
    invoke-direct {v2, p2, v3}, Ldlu;-><init>(Ljava/lang/Object;I)V

    .line 16
    .line 17
    .line 18
    invoke-static {p4, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 19
    .line 20
    .line 21
    invoke-static {p5, v1}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 22
    .line 23
    .line 24
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 25
    .line 26
    .line 27
    iput-object p1, p0, Lfvw;->g:Lnyp;

    .line 28
    .line 29
    iput-object v2, p0, Lfvw;->h:Lacxh;

    .line 30
    .line 31
    iput-object p3, p0, Lfvw;->c:Ladci;

    .line 32
    .line 33
    iput-object p4, p0, Lfvw;->i:Lzzx;

    .line 34
    .line 35
    iput-object p5, p0, Lfvw;->d:Lmph;

    .line 36
    .line 37
    iput-object p6, p0, Lfvw;->e:Lacxh;

    .line 38
    .line 39
    return-void
.end method


# virtual methods
.method public final a(Ljava/util/List;Lacvx;)Ljava/lang/Object;
    .locals 9

    .line 1
    instance-of v0, p2, Lfvr;

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    move-object v0, p2

    .line 6
    check-cast v0, Lfvr;

    .line 7
    .line 8
    iget v1, v0, Lfvr;->f:I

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
    iput v1, v0, Lfvr;->f:I

    .line 18
    .line 19
    goto :goto_0

    .line 20
    :cond_0
    new-instance v0, Lfvr;

    .line 21
    .line 22
    invoke-direct {v0, p0, p2}, Lfvr;-><init>(Lfvw;Lacvx;)V

    .line 23
    .line 24
    .line 25
    :goto_0
    iget-object p2, v0, Lfvr;->d:Ljava/lang/Object;

    .line 26
    .line 27
    sget-object v1, Lacwf;->a:Lacwf;

    .line 28
    .line 29
    iget v2, v0, Lfvr;->f:I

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
    iget-object p0, v0, Lfvr;->c:Ljava/lang/Object;

    .line 37
    .line 38
    iget-object p1, v0, Lfvr;->b:Ljava/lang/Object;

    .line 39
    .line 40
    iget-object v0, v0, Lfvr;->a:Ljava/lang/Object;

    .line 41
    .line 42
    invoke-static {p2}, Lacsp;->P(Ljava/lang/Object;)V

    .line 43
    .line 44
    .line 45
    move-object v1, p1

    .line 46
    goto :goto_3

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
    invoke-static {p2}, Lacsp;->P(Ljava/lang/Object;)V

    .line 56
    .line 57
    .line 58
    iget-object p2, p0, Lfvw;->h:Lacxh;

    .line 59
    .line 60
    new-instance v2, Ljava/util/LinkedHashMap;

    .line 61
    .line 62
    invoke-direct {v2}, Ljava/util/LinkedHashMap;-><init>()V

    .line 63
    .line 64
    .line 65
    new-instance v4, Ljava/util/LinkedHashSet;

    .line 66
    .line 67
    invoke-direct {v4}, Ljava/util/LinkedHashSet;-><init>()V

    .line 68
    .line 69
    .line 70
    invoke-interface {p1}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 71
    .line 72
    .line 73
    move-result-object p1

    .line 74
    :goto_1
    move-object v5, p2

    .line 75
    check-cast v5, Ldlu;

    .line 76
    .line 77
    iget-object v5, v5, Ldlu;->a:Ljava/lang/Object;

    .line 78
    .line 79
    invoke-interface {p1}, Ljava/util/Iterator;->hasNext()Z

    .line 80
    .line 81
    .line 82
    move-result v6

    .line 83
    if-eqz v6, :cond_4

    .line 84
    .line 85
    invoke-interface {p1}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 86
    .line 87
    .line 88
    move-result-object v6

    .line 89
    check-cast v6, Ljava/lang/String;

    .line 90
    .line 91
    invoke-static {v6}, Lkbj;->a(Ljava/lang/String;)Lkbj;

    .line 92
    .line 93
    .line 94
    move-result-object v7

    .line 95
    check-cast v5, Landroid/util/LruCache;

    .line 96
    .line 97
    invoke-virtual {v5, v7}, Landroid/util/LruCache;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 98
    .line 99
    .line 100
    move-result-object v5

    .line 101
    check-cast v5, Ljava/util/List;

    .line 102
    .line 103
    if-eqz v5, :cond_3

    .line 104
    .line 105
    invoke-interface {v2, v6, v5}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 106
    .line 107
    .line 108
    goto :goto_2

    .line 109
    :cond_3
    invoke-interface {v4, v6}, Ljava/util/Set;->add(Ljava/lang/Object;)Z

    .line 110
    .line 111
    .line 112
    :goto_2
    goto :goto_1

    .line 113
    :cond_4
    invoke-interface {v4}, Ljava/util/Collection;->isEmpty()Z

    .line 114
    .line 115
    .line 116
    move-result p1

    .line 117
    if-nez p1, :cond_9

    .line 118
    .line 119
    iput-object v5, v0, Lfvr;->a:Ljava/lang/Object;

    .line 120
    .line 121
    iput-object v2, v0, Lfvr;->b:Ljava/lang/Object;

    .line 122
    .line 123
    iput-object v4, v0, Lfvr;->c:Ljava/lang/Object;

    .line 124
    .line 125
    iput v3, v0, Lfvr;->f:I

    .line 126
    .line 127
    invoke-virtual {p0, v4, v0}, Lfvw;->e(Ljava/util/Collection;Lacvx;)Ljava/lang/Object;

    .line 128
    .line 129
    .line 130
    move-result-object p2

    .line 131
    if-eq p2, v1, :cond_a

    .line 132
    .line 133
    move-object v1, v2

    .line 134
    move-object p0, v4

    .line 135
    move-object v0, v5

    .line 136
    :goto_3
    check-cast p2, Ljava/util/List;

    .line 137
    .line 138
    invoke-interface {p0}, Ljava/util/Set;->iterator()Ljava/util/Iterator;

    .line 139
    .line 140
    .line 141
    move-result-object p0

    .line 142
    :goto_4
    invoke-interface {p0}, Ljava/util/Iterator;->hasNext()Z

    .line 143
    .line 144
    .line 145
    move-result p1

    .line 146
    if-eqz p1, :cond_a

    .line 147
    .line 148
    invoke-interface {p0}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 149
    .line 150
    .line 151
    move-result-object p1

    .line 152
    check-cast p1, Ljava/lang/String;

    .line 153
    .line 154
    invoke-static {p1}, Lkbj;->a(Ljava/lang/String;)Lkbj;

    .line 155
    .line 156
    .line 157
    move-result-object v2

    .line 158
    new-instance v4, Ljava/util/ArrayList;

    .line 159
    .line 160
    invoke-direct {v4}, Ljava/util/ArrayList;-><init>()V

    .line 161
    .line 162
    .line 163
    invoke-interface {p2}, Ljava/lang/Iterable;->iterator()Ljava/util/Iterator;

    .line 164
    .line 165
    .line 166
    move-result-object v5

    .line 167
    :goto_5
    invoke-interface {v5}, Ljava/util/Iterator;->hasNext()Z

    .line 168
    .line 169
    .line 170
    move-result v6

    .line 171
    if-eqz v6, :cond_8

    .line 172
    .line 173
    invoke-interface {v5}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 174
    .line 175
    .line 176
    move-result-object v6

    .line 177
    move-object v7, v6

    .line 178
    check-cast v7, Lfuw;

    .line 179
    .line 180
    const-string v8, "query"

    .line 181
    .line 182
    invoke-static {p1, v8}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 183
    .line 184
    .line 185
    iget-object v8, v7, Lfuw;->b:Ljava/lang/String;

    .line 186
    .line 187
    invoke-static {v8, p1, v3}, Lacyo;->ak(Ljava/lang/CharSequence;Ljava/lang/CharSequence;Z)Z

    .line 188
    .line 189
    .line 190
    move-result v8

    .line 191
    if-nez v8, :cond_6

    .line 192
    .line 193
    iget-object v7, v7, Lfuw;->e:Ljava/util/List;

    .line 194
    .line 195
    instance-of v8, v7, Ljava/util/Collection;

    .line 196
    .line 197
    if-eqz v8, :cond_5

    .line 198
    .line 199
    invoke-interface {v7}, Ljava/util/Collection;->isEmpty()Z

    .line 200
    .line 201
    .line 202
    move-result v8

    .line 203
    if-nez v8, :cond_7

    .line 204
    .line 205
    :cond_5
    check-cast v7, Lacvd;

    .line 206
    .line 207
    const/4 v8, 0x0

    .line 208
    invoke-virtual {v7, v8}, Lacvd;->listIterator(I)Ljava/util/ListIterator;

    .line 209
    .line 210
    .line 211
    move-result-object v7

    .line 212
    :goto_6
    invoke-interface {v7}, Ljava/util/Iterator;->hasNext()Z

    .line 213
    .line 214
    .line 215
    move-result v8

    .line 216
    if-eqz v8, :cond_7

    .line 217
    .line 218
    invoke-interface {v7}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 219
    .line 220
    .line 221
    move-result-object v8

    .line 222
    check-cast v8, Lfuy;

    .line 223
    .line 224
    invoke-interface {v8, p1}, Lfuy;->b(Ljava/lang/String;)Z

    .line 225
    .line 226
    .line 227
    move-result v8

    .line 228
    if-nez v8, :cond_6

    .line 229
    .line 230
    goto :goto_6

    .line 231
    :cond_6
    invoke-interface {v4, v6}, Ljava/util/Collection;->add(Ljava/lang/Object;)Z

    .line 232
    .line 233
    .line 234
    :cond_7
    goto :goto_5

    .line 235
    :cond_8
    move-object v5, v0

    .line 236
    check-cast v5, Landroid/util/LruCache;

    .line 237
    .line 238
    invoke-virtual {v5, v2, v4}, Landroid/util/LruCache;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 239
    .line 240
    .line 241
    invoke-interface {v1, p1, v4}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 242
    .line 243
    .line 244
    goto :goto_4

    .line 245
    :cond_9
    move-object v1, v2

    .line 246
    :cond_a
    return-object v1
.end method

.method public final b(Ljava/util/List;Lkbf;Lacvx;)Ljava/lang/Object;
    .locals 21

    .line 1
    move-object/from16 v0, p0

    .line 2
    .line 3
    move-object/from16 v1, p1

    .line 4
    .line 5
    move-object/from16 v2, p3

    .line 6
    .line 7
    instance-of v3, v2, Lfvs;

    .line 8
    .line 9
    if-eqz v3, :cond_0

    .line 10
    .line 11
    move-object v3, v2

    .line 12
    check-cast v3, Lfvs;

    .line 13
    .line 14
    iget v4, v3, Lfvs;->e:I

    .line 15
    .line 16
    const/high16 v5, -0x80000000

    .line 17
    .line 18
    and-int v6, v4, v5

    .line 19
    .line 20
    if-eqz v6, :cond_0

    .line 21
    .line 22
    sub-int/2addr v4, v5

    .line 23
    iput v4, v3, Lfvs;->e:I

    .line 24
    .line 25
    goto :goto_0

    .line 26
    :cond_0
    new-instance v3, Lfvs;

    .line 27
    .line 28
    invoke-direct {v3, v0, v2}, Lfvs;-><init>(Lfvw;Lacvx;)V

    .line 29
    .line 30
    .line 31
    :goto_0
    iget-object v2, v3, Lfvs;->c:Ljava/lang/Object;

    .line 32
    .line 33
    sget-object v4, Lacwf;->a:Lacwf;

    .line 34
    .line 35
    iget v5, v3, Lfvs;->e:I

    .line 36
    .line 37
    const/4 v6, 0x1

    .line 38
    if-eqz v5, :cond_2

    .line 39
    .line 40
    if-ne v5, v6, :cond_1

    .line 41
    .line 42
    iget-object v1, v3, Lfvs;->b:Ljava/lang/Object;

    .line 43
    .line 44
    iget-object v3, v3, Lfvs;->a:Ljava/lang/Object;

    .line 45
    .line 46
    invoke-static {v2}, Lacsp;->P(Ljava/lang/Object;)V

    .line 47
    .line 48
    .line 49
    move-object v8, v1

    .line 50
    move-object v1, v3

    .line 51
    goto :goto_2

    .line 52
    :cond_1
    new-instance v0, Ljava/lang/IllegalStateException;

    .line 53
    .line 54
    const-string v1, "call to \'resume\' before \'invoke\' with coroutine"

    .line 55
    .line 56
    invoke-direct {v0, v1}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 57
    .line 58
    .line 59
    throw v0

    .line 60
    :cond_2
    invoke-static {v2}, Lacsp;->P(Ljava/lang/Object;)V

    .line 61
    .line 62
    .line 63
    invoke-interface {v1}, Ljava/util/List;->isEmpty()Z

    .line 64
    .line 65
    .line 66
    move-result v2

    .line 67
    if-nez v2, :cond_a

    .line 68
    .line 69
    new-instance v2, Ljava/util/ArrayList;

    .line 70
    .line 71
    const/16 v5, 0xa

    .line 72
    .line 73
    invoke-static {v1, v5}, Lzws;->aw(Ljava/lang/Iterable;I)I

    .line 74
    .line 75
    .line 76
    move-result v5

    .line 77
    invoke-direct {v2, v5}, Ljava/util/ArrayList;-><init>(I)V

    .line 78
    .line 79
    .line 80
    invoke-interface {v1}, Ljava/lang/Iterable;->iterator()Ljava/util/Iterator;

    .line 81
    .line 82
    .line 83
    move-result-object v5

    .line 84
    :goto_1
    invoke-interface {v5}, Ljava/util/Iterator;->hasNext()Z

    .line 85
    .line 86
    .line 87
    move-result v7

    .line 88
    if-eqz v7, :cond_3

    .line 89
    .line 90
    invoke-interface {v5}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 91
    .line 92
    .line 93
    move-result-object v7

    .line 94
    check-cast v7, Lfvx;

    .line 95
    .line 96
    iget-object v7, v7, Lfvx;->b:Ljava/lang/String;

    .line 97
    .line 98
    invoke-interface {v2, v7}, Ljava/util/Collection;->add(Ljava/lang/Object;)Z

    .line 99
    .line 100
    .line 101
    goto :goto_1

    .line 102
    :cond_3
    iput-object v1, v3, Lfvs;->a:Ljava/lang/Object;

    .line 103
    .line 104
    move-object/from16 v5, p2

    .line 105
    .line 106
    iput-object v5, v3, Lfvs;->b:Ljava/lang/Object;

    .line 107
    .line 108
    iput v6, v3, Lfvs;->e:I

    .line 109
    .line 110
    invoke-virtual {v0, v2, v3}, Lfvw;->a(Ljava/util/List;Lacvx;)Ljava/lang/Object;

    .line 111
    .line 112
    .line 113
    move-result-object v2

    .line 114
    if-eq v2, v4, :cond_b

    .line 115
    .line 116
    move-object v8, v5

    .line 117
    :goto_2
    check-cast v2, Ljava/util/Map;

    .line 118
    .line 119
    invoke-interface {v1}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 120
    .line 121
    .line 122
    move-result-object v1

    .line 123
    :goto_3
    invoke-interface {v1}, Ljava/util/Iterator;->hasNext()Z

    .line 124
    .line 125
    .line 126
    move-result v3

    .line 127
    if-eqz v3, :cond_a

    .line 128
    .line 129
    invoke-interface {v1}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 130
    .line 131
    .line 132
    move-result-object v3

    .line 133
    move-object v12, v3

    .line 134
    check-cast v12, Lfvx;

    .line 135
    .line 136
    iget-object v3, v12, Lfvx;->b:Ljava/lang/String;

    .line 137
    .line 138
    invoke-interface {v2, v3}, Ljava/util/Map;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 139
    .line 140
    .line 141
    move-result-object v4

    .line 142
    check-cast v4, Ljava/util/List;

    .line 143
    .line 144
    if-nez v4, :cond_4

    .line 145
    .line 146
    sget-object v4, Lacuo;->a:Lacuo;

    .line 147
    .line 148
    :cond_4
    new-instance v5, Ljava/util/ArrayList;

    .line 149
    .line 150
    invoke-direct {v5}, Ljava/util/ArrayList;-><init>()V

    .line 151
    .line 152
    .line 153
    invoke-interface {v4}, Ljava/lang/Iterable;->iterator()Ljava/util/Iterator;

    .line 154
    .line 155
    .line 156
    move-result-object v4

    .line 157
    :goto_4
    invoke-interface {v4}, Ljava/util/Iterator;->hasNext()Z

    .line 158
    .line 159
    .line 160
    move-result v7

    .line 161
    if-eqz v7, :cond_8

    .line 162
    .line 163
    invoke-interface {v4}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 164
    .line 165
    .line 166
    move-result-object v7

    .line 167
    move-object v9, v7

    .line 168
    check-cast v9, Lfuw;

    .line 169
    .line 170
    new-instance v7, Lfvq;

    .line 171
    .line 172
    const/4 v10, 0x0

    .line 173
    invoke-direct {v7, v10}, Lfvq;-><init>(I)V

    .line 174
    .line 175
    .line 176
    invoke-static {v9, v3, v7}, Lfhf;->i(Lfuw;Ljava/lang/String;Lacxw;)Z

    .line 177
    .line 178
    .line 179
    move-result v7

    .line 180
    if-eqz v7, :cond_5

    .line 181
    .line 182
    iget-object v7, v0, Lfvw;->i:Lzzx;

    .line 183
    .line 184
    iget-object v10, v9, Lfuw;->b:Ljava/lang/String;

    .line 185
    .line 186
    iget-object v11, v9, Lfuw;->c:Landroid/net/Uri;

    .line 187
    .line 188
    invoke-virtual/range {v7 .. v12}, Lzzx;->r(Lkbf;Lfuw;Ljava/lang/CharSequence;Landroid/net/Uri;Lfvx;)Lkbi;

    .line 189
    .line 190
    .line 191
    move-result-object v7

    .line 192
    goto :goto_5

    .line 193
    :cond_5
    iget v7, v12, Lfvx;->c:I

    .line 194
    .line 195
    invoke-virtual {v3}, Ljava/lang/String;->length()I

    .line 196
    .line 197
    .line 198
    move-result v10

    .line 199
    const/4 v11, 0x0

    .line 200
    if-gt v7, v10, :cond_6

    .line 201
    .line 202
    new-instance v7, Lfvq;

    .line 203
    .line 204
    invoke-direct {v7, v6}, Lfvq;-><init>(I)V

    .line 205
    .line 206
    .line 207
    invoke-static {v9, v3, v7}, Lfhf;->i(Lfuw;Ljava/lang/String;Lacxw;)Z

    .line 208
    .line 209
    .line 210
    move-result v7

    .line 211
    if-eqz v7, :cond_6

    .line 212
    .line 213
    iget-object v11, v0, Lfvw;->i:Lzzx;

    .line 214
    .line 215
    invoke-interface {v8}, Lkbf;->a()Landroid/content/Context;

    .line 216
    .line 217
    .line 218
    move-result-object v7

    .line 219
    const-string v10, "getKeyboardContext(...)"

    .line 220
    .line 221
    invoke-static {v7, v10}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 222
    .line 223
    .line 224
    iget-object v10, v9, Lfuw;->b:Ljava/lang/String;

    .line 225
    .line 226
    invoke-static {v7, v10, v3}, Lgqi;->ah(Landroid/content/Context;Ljava/lang/String;Ljava/lang/String;)Ljava/lang/CharSequence;

    .line 227
    .line 228
    .line 229
    move-result-object v14

    .line 230
    iget-object v13, v9, Lfuw;->c:Landroid/net/Uri;

    .line 231
    .line 232
    invoke-virtual {v14}, Ljava/lang/Object;->toString()Ljava/lang/String;

    .line 233
    .line 234
    .line 235
    move-result-object v10

    .line 236
    const-string v7, "delegate"

    .line 237
    .line 238
    invoke-static {v8, v7}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 239
    .line 240
    .line 241
    const-string v7, "label"

    .line 242
    .line 243
    invoke-static {v14, v7}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 244
    .line 245
    .line 246
    const-string v7, "contextWord"

    .line 247
    .line 248
    invoke-static {v12, v7}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 249
    .line 250
    .line 251
    const-string v7, "insertText"

    .line 252
    .line 253
    invoke-static {v10, v7}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 254
    .line 255
    .line 256
    new-instance v15, Lkbi;

    .line 257
    .line 258
    new-instance v19, Lfvf;

    .line 259
    .line 260
    move-object v9, v12

    .line 261
    const/4 v12, 0x0

    .line 262
    move-object/from16 v7, v19

    .line 263
    .line 264
    invoke-direct/range {v7 .. v12}, Lfvf;-><init>(Lkbf;Lfvx;Ljava/lang/String;Lzzx;I)V

    .line 265
    .line 266
    .line 267
    move-object v12, v9

    .line 268
    move-object/from16 v16, v13

    .line 269
    .line 270
    new-instance v13, Lkde;

    .line 271
    .line 272
    const v17, 0x7f0803fa

    .line 273
    .line 274
    .line 275
    const/16 v20, 0x0

    .line 276
    .line 277
    move-object v7, v15

    .line 278
    const/4 v15, 0x0

    .line 279
    move-object/from16 v18, v14

    .line 280
    .line 281
    invoke-direct/range {v13 .. v20}, Lkde;-><init>(Ljava/lang/CharSequence;Ljava/lang/String;Landroid/net/Uri;ILjava/lang/CharSequence;Landroid/view/View$OnClickListener;Ljava/util/function/Function;)V

    .line 282
    .line 283
    .line 284
    const-string v9, "description"

    .line 285
    .line 286
    invoke-direct {v7, v13, v9}, Lkbi;-><init>(Lkbk;Ljava/lang/String;)V

    .line 287
    .line 288
    .line 289
    goto :goto_5

    .line 290
    :cond_6
    move-object v7, v11

    .line 291
    :goto_5
    if-eqz v7, :cond_7

    .line 292
    .line 293
    invoke-interface {v5, v7}, Ljava/util/Collection;->add(Ljava/lang/Object;)Z

    .line 294
    .line 295
    .line 296
    :cond_7
    goto/16 :goto_4

    .line 297
    .line 298
    :cond_8
    invoke-interface {v5}, Ljava/util/Collection;->isEmpty()Z

    .line 299
    .line 300
    .line 301
    move-result v3

    .line 302
    if-nez v3, :cond_9

    .line 303
    .line 304
    move-object v4, v5

    .line 305
    goto :goto_6

    .line 306
    :cond_9
    goto/16 :goto_3

    .line 307
    .line 308
    :cond_a
    sget-object v4, Lacuo;->a:Lacuo;

    .line 309
    .line 310
    :cond_b
    :goto_6
    return-object v4
.end method

.method public final c(Lkbf;Lacvx;)Ljava/lang/Object;
    .locals 7

    .line 1
    instance-of v0, p2, Lfvt;

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    move-object v0, p2

    .line 6
    check-cast v0, Lfvt;

    .line 7
    .line 8
    iget v1, v0, Lfvt;->d:I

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
    iput v1, v0, Lfvt;->d:I

    .line 18
    .line 19
    goto :goto_0

    .line 20
    :cond_0
    new-instance v0, Lfvt;

    .line 21
    .line 22
    invoke-direct {v0, p0, p2}, Lfvt;-><init>(Lfvw;Lacvx;)V

    .line 23
    .line 24
    .line 25
    :goto_0
    iget-object p2, v0, Lfvt;->b:Ljava/lang/Object;

    .line 26
    .line 27
    sget-object v1, Lacwf;->a:Lacwf;

    .line 28
    .line 29
    iget v2, v0, Lfvt;->d:I

    .line 30
    .line 31
    const/4 v3, 0x1

    .line 32
    const/4 v4, 0x0

    .line 33
    if-eqz v2, :cond_2

    .line 34
    .line 35
    if-ne v2, v3, :cond_1

    .line 36
    .line 37
    iget-object p1, v0, Lfvt;->a:Ljava/lang/Object;

    .line 38
    .line 39
    invoke-static {p2}, Lacsp;->P(Ljava/lang/Object;)V

    .line 40
    .line 41
    .line 42
    goto :goto_1

    .line 43
    :cond_1
    new-instance p0, Ljava/lang/IllegalStateException;

    .line 44
    .line 45
    const-string p1, "call to \'resume\' before \'invoke\' with coroutine"

    .line 46
    .line 47
    invoke-direct {p0, p1}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 48
    .line 49
    .line 50
    throw p0

    .line 51
    :cond_2
    invoke-static {p2}, Lacsp;->P(Ljava/lang/Object;)V

    .line 52
    .line 53
    .line 54
    iget-object p2, p0, Lfvw;->e:Lacxh;

    .line 55
    .line 56
    invoke-interface {p2}, Lacxh;->a()Ljava/lang/Object;

    .line 57
    .line 58
    .line 59
    move-result-object p2

    .line 60
    if-eqz p2, :cond_3

    .line 61
    .line 62
    iget-object v2, p0, Lfvw;->d:Lmph;

    .line 63
    .line 64
    invoke-interface {v2}, Lmph;->e()Lj$/time/Instant;

    .line 65
    .line 66
    .line 67
    move-result-object v2

    .line 68
    const-string v5, "instant(...)"

    .line 69
    .line 70
    invoke-static {v2, v5}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 71
    .line 72
    .line 73
    check-cast p2, Lfwi;

    .line 74
    .line 75
    iget-object v5, p2, Lfwi;->b:Lj$/time/Instant;

    .line 76
    .line 77
    invoke-static {v2, v5}, Lswy;->k(Lj$/time/Instant;Lj$/time/Instant;)Lj$/time/Duration;

    .line 78
    .line 79
    .line 80
    move-result-object v2

    .line 81
    sget-object v5, Lfvw;->a:Lj$/time/Duration;

    .line 82
    .line 83
    invoke-virtual {v2, v5}, Lj$/time/Duration;->compareTo(Lj$/time/Duration;)I

    .line 84
    .line 85
    .line 86
    move-result v2

    .line 87
    if-gez v2, :cond_3

    .line 88
    .line 89
    iget-object v2, p0, Lfvw;->i:Lzzx;

    .line 90
    .line 91
    iget-wide v5, p2, Lfwi;->a:J

    .line 92
    .line 93
    iput-object p1, v0, Lfvt;->a:Ljava/lang/Object;

    .line 94
    .line 95
    iput v3, v0, Lfvt;->d:I

    .line 96
    .line 97
    invoke-virtual {v2, v5, v6, v0}, Lzzx;->s(JLacvx;)Ljava/lang/Object;

    .line 98
    .line 99
    .line 100
    move-result-object p2

    .line 101
    if-eq p2, v1, :cond_5

    .line 102
    .line 103
    :goto_1
    check-cast p2, Lfuw;

    .line 104
    .line 105
    if-nez p2, :cond_4

    .line 106
    .line 107
    :cond_3
    move-object v1, v4

    .line 108
    goto :goto_2

    .line 109
    :cond_4
    iget-object p0, p0, Lfvw;->i:Lzzx;

    .line 110
    .line 111
    iget-object v0, p2, Lfuw;->b:Ljava/lang/String;

    .line 112
    .line 113
    iget-object v1, p2, Lfuw;->c:Landroid/net/Uri;

    .line 114
    .line 115
    invoke-static {p0, p1, p2, v0, v1}, Lzzx;->w(Lzzx;Lkbf;Lfuw;Ljava/lang/CharSequence;Landroid/net/Uri;)Lkbi;

    .line 116
    .line 117
    .line 118
    move-result-object v1

    .line 119
    :cond_5
    :goto_2
    return-object v1
.end method

.method public final d(Lkbj;Lkbf;Lacvx;)Ljava/lang/Object;
    .locals 10

    .line 1
    instance-of v0, p3, Lfvu;

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    move-object v0, p3

    .line 6
    check-cast v0, Lfvu;

    .line 7
    .line 8
    iget v1, v0, Lfvu;->d:I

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
    iput v1, v0, Lfvu;->d:I

    .line 18
    .line 19
    goto :goto_0

    .line 20
    :cond_0
    new-instance v0, Lfvu;

    .line 21
    .line 22
    invoke-direct {v0, p0, p3}, Lfvu;-><init>(Lfvw;Lacvx;)V

    .line 23
    .line 24
    .line 25
    :goto_0
    iget-object p3, v0, Lfvu;->b:Ljava/lang/Object;

    .line 26
    .line 27
    sget-object v1, Lacwf;->a:Lacwf;

    .line 28
    .line 29
    iget v2, v0, Lfvu;->d:I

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
    invoke-static {p3}, Lacsp;->P(Ljava/lang/Object;)V

    .line 40
    .line 41
    .line 42
    goto/16 :goto_6

    .line 43
    .line 44
    :cond_1
    new-instance p0, Ljava/lang/IllegalStateException;

    .line 45
    .line 46
    const-string p1, "call to \'resume\' before \'invoke\' with coroutine"

    .line 47
    .line 48
    invoke-direct {p0, p1}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 49
    .line 50
    .line 51
    throw p0

    .line 52
    :cond_2
    iget-object p2, v0, Lfvu;->a:Ljava/lang/Object;

    .line 53
    .line 54
    invoke-static {p3}, Lacsp;->P(Ljava/lang/Object;)V

    .line 55
    .line 56
    .line 57
    goto/16 :goto_5

    .line 58
    .line 59
    :cond_3
    invoke-static {p3}, Lacsp;->P(Ljava/lang/Object;)V

    .line 60
    .line 61
    .line 62
    const-string p3, "<this>"

    .line 63
    .line 64
    invoke-static {p1, p3}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 65
    .line 66
    .line 67
    iget-object p1, p1, Lkbj;->b:Lpfx;

    .line 68
    .line 69
    if-eqz p1, :cond_9

    .line 70
    .line 71
    invoke-virtual {p1}, Lpfx;->k()Ljava/lang/CharSequence;

    .line 72
    .line 73
    .line 74
    move-result-object p1

    .line 75
    if-eqz p1, :cond_9

    .line 76
    .line 77
    invoke-interface {p1}, Ljava/lang/CharSequence;->length()I

    .line 78
    .line 79
    .line 80
    move-result p3

    .line 81
    if-nez p3, :cond_4

    .line 82
    .line 83
    sget-object p1, Lacuo;->a:Lacuo;

    .line 84
    .line 85
    goto/16 :goto_4

    .line 86
    .line 87
    :cond_4
    invoke-interface {p1}, Ljava/lang/CharSequence;->length()I

    .line 88
    .line 89
    .line 90
    move-result p3

    .line 91
    add-int/lit8 p3, p3, -0x1

    .line 92
    .line 93
    const/4 v2, 0x0

    .line 94
    if-ltz p3, :cond_6

    .line 95
    .line 96
    :goto_1
    add-int/lit8 v5, p3, -0x1

    .line 97
    .line 98
    invoke-interface {p1, p3}, Ljava/lang/CharSequence;->charAt(I)C

    .line 99
    .line 100
    .line 101
    move-result v6

    .line 102
    invoke-static {v6}, Lacyz;->f(C)Z

    .line 103
    .line 104
    .line 105
    move-result v6

    .line 106
    if-nez v6, :cond_5

    .line 107
    .line 108
    add-int/2addr p3, v4

    .line 109
    invoke-interface {p1, v2, p3}, Ljava/lang/CharSequence;->subSequence(II)Ljava/lang/CharSequence;

    .line 110
    .line 111
    .line 112
    move-result-object p3

    .line 113
    goto :goto_2

    .line 114
    :cond_5
    if-ltz v5, :cond_6

    .line 115
    .line 116
    move p3, v5

    .line 117
    goto :goto_1

    .line 118
    :cond_6
    const-string p3, ""

    .line 119
    .line 120
    :goto_2
    invoke-interface {p3}, Ljava/lang/CharSequence;->length()I

    .line 121
    .line 122
    .line 123
    move-result v5

    .line 124
    if-nez v5, :cond_7

    .line 125
    .line 126
    sget-object p1, Lacuo;->a:Lacuo;

    .line 127
    .line 128
    goto :goto_4

    .line 129
    :cond_7
    sget-object v5, Lfvw;->b:Laday;

    .line 130
    .line 131
    invoke-virtual {v5, p3}, Laday;->g(Ljava/lang/CharSequence;)Ladah;

    .line 132
    .line 133
    .line 134
    move-result-object v5

    .line 135
    new-instance v6, Lext;

    .line 136
    .line 137
    const/4 v7, 0x6

    .line 138
    invoke-direct {v6, v7}, Lext;-><init>(I)V

    .line 139
    .line 140
    .line 141
    new-instance v7, Ladag;

    .line 142
    .line 143
    invoke-direct {v7, v5, v6, v3}, Ladag;-><init>(Ladah;Lacxs;I)V

    .line 144
    .line 145
    .line 146
    invoke-static {v2}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 147
    .line 148
    .line 149
    move-result-object v2

    .line 150
    new-instance v5, Lbpd;

    .line 151
    .line 152
    const/4 v6, 0x7

    .line 153
    invoke-direct {v5, v2, v6}, Lbpd;-><init>(Ljava/lang/Object;I)V

    .line 154
    .line 155
    .line 156
    invoke-static {v5, v7}, Lzyr;->i(Ladah;Ladah;)Ladah;

    .line 157
    .line 158
    .line 159
    move-result-object v2

    .line 160
    invoke-static {v2}, Lzyr;->f(Ladah;)Ljava/util/List;

    .line 161
    .line 162
    .line 163
    move-result-object v2

    .line 164
    const/4 v5, 0x5

    .line 165
    invoke-static {v2, v5}, Lzws;->bc(Ljava/util/List;I)Ljava/util/List;

    .line 166
    .line 167
    .line 168
    move-result-object v2

    .line 169
    new-instance v5, Ljava/util/ArrayList;

    .line 170
    .line 171
    const/16 v6, 0xa

    .line 172
    .line 173
    invoke-static {v2, v6}, Lzws;->aw(Ljava/lang/Iterable;I)I

    .line 174
    .line 175
    .line 176
    move-result v6

    .line 177
    invoke-direct {v5, v6}, Ljava/util/ArrayList;-><init>(I)V

    .line 178
    .line 179
    .line 180
    invoke-interface {v2}, Ljava/lang/Iterable;->iterator()Ljava/util/Iterator;

    .line 181
    .line 182
    .line 183
    move-result-object v2

    .line 184
    :goto_3
    invoke-interface {v2}, Ljava/util/Iterator;->hasNext()Z

    .line 185
    .line 186
    .line 187
    move-result v6

    .line 188
    if-eqz v6, :cond_8

    .line 189
    .line 190
    invoke-interface {v2}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 191
    .line 192
    .line 193
    move-result-object v6

    .line 194
    check-cast v6, Ljava/lang/Number;

    .line 195
    .line 196
    invoke-virtual {v6}, Ljava/lang/Number;->intValue()I

    .line 197
    .line 198
    .line 199
    move-result v6

    .line 200
    new-instance v7, Lfvx;

    .line 201
    .line 202
    invoke-interface {p3}, Ljava/lang/CharSequence;->length()I

    .line 203
    .line 204
    .line 205
    move-result v8

    .line 206
    invoke-interface {p3, v6, v8}, Ljava/lang/CharSequence;->subSequence(II)Ljava/lang/CharSequence;

    .line 207
    .line 208
    .line 209
    move-result-object v8

    .line 210
    invoke-virtual {v8}, Ljava/lang/Object;->toString()Ljava/lang/String;

    .line 211
    .line 212
    .line 213
    move-result-object v8

    .line 214
    invoke-interface {p1}, Ljava/lang/CharSequence;->length()I

    .line 215
    .line 216
    .line 217
    move-result v9

    .line 218
    sub-int/2addr v9, v6

    .line 219
    invoke-direct {v7, v8, v9}, Lfvx;-><init>(Ljava/lang/String;I)V

    .line 220
    .line 221
    .line 222
    invoke-interface {v5, v7}, Ljava/util/Collection;->add(Ljava/lang/Object;)Z

    .line 223
    .line 224
    .line 225
    goto :goto_3

    .line 226
    :cond_8
    move-object p1, v5

    .line 227
    goto :goto_4

    .line 228
    :cond_9
    sget-object p1, Lacuo;->a:Lacuo;

    .line 229
    .line 230
    :goto_4
    iput-object p2, v0, Lfvu;->a:Ljava/lang/Object;

    .line 231
    .line 232
    iput v4, v0, Lfvu;->d:I

    .line 233
    .line 234
    invoke-virtual {p0, p1, p2, v0}, Lfvw;->b(Ljava/util/List;Lkbf;Lacvx;)Ljava/lang/Object;

    .line 235
    .line 236
    .line 237
    move-result-object p3

    .line 238
    if-eq p3, v1, :cond_b

    .line 239
    .line 240
    :goto_5
    check-cast p3, Ljava/util/List;

    .line 241
    .line 242
    invoke-interface {p3}, Ljava/util/Collection;->isEmpty()Z

    .line 243
    .line 244
    .line 245
    move-result p1

    .line 246
    if-nez p1, :cond_a

    .line 247
    .line 248
    move-object v1, p3

    .line 249
    goto :goto_7

    .line 250
    :cond_a
    const/4 p1, 0x0

    .line 251
    iput-object p1, v0, Lfvu;->a:Ljava/lang/Object;

    .line 252
    .line 253
    iput v3, v0, Lfvu;->d:I

    .line 254
    .line 255
    invoke-virtual {p0, p2, v0}, Lfvw;->c(Lkbf;Lacvx;)Ljava/lang/Object;

    .line 256
    .line 257
    .line 258
    move-result-object p3

    .line 259
    if-eq p3, v1, :cond_b

    .line 260
    .line 261
    :goto_6
    invoke-static {p3}, Lzws;->am(Ljava/lang/Object;)Ljava/util/List;

    .line 262
    .line 263
    .line 264
    move-result-object v1

    .line 265
    :cond_b
    :goto_7
    return-object v1
.end method

.method public final e(Ljava/util/Collection;Lacvx;)Ljava/lang/Object;
    .locals 14

    .line 1
    move-object/from16 v0, p2

    .line 2
    .line 3
    instance-of v1, v0, Lfvv;

    .line 4
    .line 5
    if-eqz v1, :cond_0

    .line 6
    .line 7
    move-object v1, v0

    .line 8
    check-cast v1, Lfvv;

    .line 9
    .line 10
    iget v2, v1, Lfvv;->c:I

    .line 11
    .line 12
    const/high16 v3, -0x80000000

    .line 13
    .line 14
    and-int v4, v2, v3

    .line 15
    .line 16
    if-eqz v4, :cond_0

    .line 17
    .line 18
    sub-int/2addr v2, v3

    .line 19
    iput v2, v1, Lfvv;->c:I

    .line 20
    .line 21
    goto :goto_0

    .line 22
    :cond_0
    new-instance v1, Lfvv;

    .line 23
    .line 24
    invoke-direct {v1, p0, v0}, Lfvv;-><init>(Lfvw;Lacvx;)V

    .line 25
    .line 26
    .line 27
    :goto_0
    move-object v6, v1

    .line 28
    iget-object v0, v6, Lfvv;->a:Ljava/lang/Object;

    .line 29
    .line 30
    sget-object v7, Lacwf;->a:Lacwf;

    .line 31
    .line 32
    iget v1, v6, Lfvv;->c:I

    .line 33
    .line 34
    const/4 v2, 0x1

    .line 35
    if-eqz v1, :cond_2

    .line 36
    .line 37
    if-ne v1, v2, :cond_1

    .line 38
    .line 39
    invoke-static {v0}, Lacsp;->P(Ljava/lang/Object;)V

    .line 40
    .line 41
    .line 42
    goto/16 :goto_3

    .line 43
    .line 44
    :cond_1
    new-instance p0, Ljava/lang/IllegalStateException;

    .line 45
    .line 46
    const-string v0, "call to \'resume\' before \'invoke\' with coroutine"

    .line 47
    .line 48
    invoke-direct {p0, v0}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 49
    .line 50
    .line 51
    throw p0

    .line 52
    :cond_2
    invoke-static {v0}, Lacsp;->P(Ljava/lang/Object;)V

    .line 53
    .line 54
    .line 55
    invoke-interface {p1}, Ljava/util/Collection;->isEmpty()Z

    .line 56
    .line 57
    .line 58
    move-result v0

    .line 59
    if-eqz v0, :cond_3

    .line 60
    .line 61
    sget-object v7, Lacuo;->a:Lacuo;

    .line 62
    .line 63
    return-object v7

    .line 64
    :cond_3
    iget-object v0, p0, Lfvw;->g:Lnyp;

    .line 65
    .line 66
    sget-object v1, Landroid/provider/ContactsContract$Data;->CONTENT_URI:Landroid/net/Uri;

    .line 67
    .line 68
    const-string p0, "CONTENT_URI"

    .line 69
    .line 70
    invoke-static {v1, p0}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 71
    .line 72
    .line 73
    sget-object p0, Lfvb;->a:Lfvb;

    .line 74
    .line 75
    sget-object p0, Lfvb;->b:[Ljava/lang/String;

    .line 76
    .line 77
    new-instance v12, Lext;

    .line 78
    .line 79
    const/4 v3, 0x5

    .line 80
    invoke-direct {v12, v3}, Lext;-><init>(I)V

    .line 81
    .line 82
    .line 83
    const-string v11, ")"

    .line 84
    .line 85
    const/16 v13, 0x18

    .line 86
    .line 87
    const-string v9, ") OR ("

    .line 88
    .line 89
    const-string v10, "("

    .line 90
    .line 91
    move-object v8, p1

    .line 92
    invoke-static/range {v8 .. v13}, Lzws;->br(Ljava/lang/Iterable;Ljava/lang/CharSequence;Ljava/lang/CharSequence;Ljava/lang/CharSequence;Lacxs;I)Ljava/lang/String;

    .line 93
    .line 94
    .line 95
    move-result-object v3

    .line 96
    new-instance v4, Ljava/util/ArrayList;

    .line 97
    .line 98
    invoke-direct {v4}, Ljava/util/ArrayList;-><init>()V

    .line 99
    .line 100
    .line 101
    invoke-interface {p1}, Ljava/lang/Iterable;->iterator()Ljava/util/Iterator;

    .line 102
    .line 103
    .line 104
    move-result-object v5

    .line 105
    :goto_1
    invoke-interface {v5}, Ljava/util/Iterator;->hasNext()Z

    .line 106
    .line 107
    .line 108
    move-result v8

    .line 109
    const/4 v9, 0x0

    .line 110
    if-eqz v8, :cond_5

    .line 111
    .line 112
    invoke-interface {v5}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 113
    .line 114
    .line 115
    move-result-object v8

    .line 116
    check-cast v8, Ljava/lang/String;

    .line 117
    .line 118
    new-instance v10, Ljava/util/ArrayList;

    .line 119
    .line 120
    const/16 v11, 0xb

    .line 121
    .line 122
    invoke-direct {v10, v11}, Ljava/util/ArrayList;-><init>(I)V

    .line 123
    .line 124
    .line 125
    :goto_2
    if-ge v9, v11, :cond_4

    .line 126
    .line 127
    new-instance v12, Ljava/lang/StringBuilder;

    .line 128
    .line 129
    const-string v13, "%"

    .line 130
    .line 131
    invoke-direct {v12, v13}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    .line 132
    .line 133
    .line 134
    invoke-virtual {v12, v8}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 135
    .line 136
    .line 137
    const/16 v13, 0x25

    .line 138
    .line 139
    invoke-virtual {v12, v13}, Ljava/lang/StringBuilder;->append(C)Ljava/lang/StringBuilder;

    .line 140
    .line 141
    .line 142
    invoke-virtual {v12}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 143
    .line 144
    .line 145
    move-result-object v12

    .line 146
    invoke-virtual {v10, v12}, Ljava/util/ArrayList;->add(Ljava/lang/Object;)Z

    .line 147
    .line 148
    .line 149
    add-int/lit8 v9, v9, 0x1

    .line 150
    .line 151
    goto :goto_2

    .line 152
    :cond_4
    invoke-static {v4, v10}, Lzws;->aC(Ljava/util/Collection;Ljava/lang/Iterable;)V

    .line 153
    .line 154
    .line 155
    goto :goto_1

    .line 156
    :cond_5
    new-array v5, v9, [Ljava/lang/String;

    .line 157
    .line 158
    invoke-interface {v4, v5}, Ljava/util/Collection;->toArray([Ljava/lang/Object;)[Ljava/lang/Object;

    .line 159
    .line 160
    .line 161
    move-result-object v4

    .line 162
    check-cast v4, [Ljava/lang/String;

    .line 163
    .line 164
    iput v2, v6, Lfvv;->c:I

    .line 165
    .line 166
    const/4 v5, 0x0

    .line 167
    move-object v2, p0

    .line 168
    invoke-virtual/range {v0 .. v6}, Lnyp;->a(Landroid/net/Uri;[Ljava/lang/String;Ljava/lang/String;[Ljava/lang/String;Ljava/lang/String;Lacvx;)Ljava/lang/Object;

    .line 169
    .line 170
    .line 171
    move-result-object v0

    .line 172
    if-eq v0, v7, :cond_6

    .line 173
    .line 174
    :goto_3
    move-object p0, v0

    .line 175
    check-cast p0, Ljava/io/Closeable;

    .line 176
    .line 177
    :try_start_0
    move-object v0, p0

    .line 178
    check-cast v0, Lrin;

    .line 179
    .line 180
    sget-object v1, Lfvb;->a:Lfvb;

    .line 181
    .line 182
    invoke-static {v0}, Lfvb;->a(Lrin;)Ljava/util/List;

    .line 183
    .line 184
    .line 185
    move-result-object v7
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 186
    const/4 v0, 0x0

    .line 187
    invoke-static {p0, v0}, Lzws;->x(Ljava/io/Closeable;Ljava/lang/Throwable;)V

    .line 188
    .line 189
    .line 190
    goto :goto_4

    .line 191
    :catchall_0
    move-exception v0

    .line 192
    move-object v1, v0

    .line 193
    :try_start_1
    throw v1
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_1

    .line 194
    :catchall_1
    move-exception v0

    .line 195
    invoke-static {p0, v1}, Lzws;->x(Ljava/io/Closeable;Ljava/lang/Throwable;)V

    .line 196
    .line 197
    .line 198
    throw v0

    .line 199
    :cond_6
    :goto_4
    return-object v7
.end method
